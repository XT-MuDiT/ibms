const { initializeTestEnvironment, assertFails, assertSucceeds } = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

const DB_ID = "ai-studio-android-vyaparfl-15442f5f-7890-4ce8-bdf2-cc40a147675e";
let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: "demo-no-project",
    firestore: {
      host: "127.0.0.1",
      port: 8085,
      rules: fs.readFileSync("firestore.rules", "utf8"),
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

test("unauthenticated user cannot read or write IBMS collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DB_ID);
  await assertFails(unauthDb.collection("users").doc("u1").collection("products").get());
  await assertFails(
    unauthDb.collection("users").doc("u1").set({
      userId: "u1",
      businessName: "",
      ownerName: "",
      language: "EN",
    })
  );
});

test("owner can create manual blank profile, 4-level product, purchase bill, and pending staff", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const userDoc = aliceDb.collection("users").doc("alice_uid");

  await assertSucceeds(
    userDoc.set({
      userId: "alice_uid",
      businessName: "",
      ownerName: "",
      language: "HINGLISH",
      trainingModeEnabled: true,
      billCounterSale: 1,
      billCounterPurchase: 1,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    userDoc.collection("products").doc("prod_1").set({
      userId: "alice_uid",
      name: "Parle-G Gold",
      category: "Biscuits",
      itemCode: 201,
      unitLevels: 4,
      unit1Name: "Pc",
      unit2Name: "Pkt",
      unit3Name: "Ctn",
      unit4Name: "Case",
      unit1PerUnit2: 24,
      unit2PerUnit3: 12,
      unit3PerUnit4: 5,
      stockTotalPieces: 14400,
      mrp1: 10,
      cp1: 7.5,
      sp1: 8.5,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    userDoc.collection("transactions").doc("txn_1").set({
      userId: "alice_uid",
      type: "PURCHASE",
      billNumber: "PUR-001",
      billDateMs: Date.now(),
      creditDays: 7,
      dueDateMs: Date.now() + 7 * 86400000,
      partyId: "sup_1",
      partyName: "Parle Depot",
      paymentMode: "UDHAR",
      paymentStatus: "PENDING",
      totalAmount: 10000,
      paidAmount: 0,
      udharAmount: 10000,
      totalProfit: 0,
      lineItemsJson: "[]",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    userDoc.collection("staff").doc("staff_1").set({
      userId: "alice_uid",
      name: "Ramesh Kumar",
      email: "ramesh@shop.com",
      role: "INVENTORY",
      passwordHash: "abc123hash",
      verificationStatus: "PENDING",
      allowedScreens: ["STOCK", "PURCHASE", "SALES"],
      isActive: true,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
});

test("cross-user access is denied", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext("bob_uid").firestore(DB_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").collection("parties").doc("p1").set({
      userId: "alice_uid",
      name: "Sharma Agency",
      partyType: "SUPPLIER",
      routeDay: "MON",
      balance: -5000,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertFails(
    bobDb.collection("users").doc("alice_uid").collection("parties").doc("p1").get()
  );
  await assertFails(
    bobDb.collection("users").doc("alice_uid").collection("staff").doc("staff_1").get()
  );
});

test("invalid unitLevels or verificationStatus is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const userDoc = aliceDb.collection("users").doc("alice_uid");

  await assertFails(
    userDoc.collection("products").doc("bad_prod").set({
      userId: "alice_uid",
      name: "Invalid",
      category: "Tobacco",
      itemCode: 101,
      unitLevels: 6,
      unit1Name: "Pc",
      unit1PerUnit2: 1,
      unit2PerUnit3: 1,
      unit3PerUnit4: 1,
      stockTotalPieces: 10,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertFails(
    userDoc.collection("staff").doc("bad_staff").set({
      userId: "alice_uid",
      name: "Bad Staff",
      role: "BOSS",
      verificationStatus: "SUPER_ADMIN",
      isActive: true,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
});

test("owner can update product and party without modifying immutable createdAt or userId", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const userDoc = aliceDb.collection("users").doc("alice_uid");

  const prodRef = userDoc.collection("products").doc("prod_edit_1");
  await assertSucceeds(
    prodRef.set({
      userId: "alice_uid",
      name: "Gold Flake Kings",
      category: "Tobacco",
      itemCode: 101,
      unitLevels: 2,
      unit1Name: "Pkt",
      unit2Name: "Ctn",
      unit1PerUnit2: 10,
      unit2PerUnit3: 1,
      unit3PerUnit4: 1,
      stockTotalPieces: 100,
      mrp1: 170,
      cp1: 145,
      sp1: 155,
      mrp2: 1700,
      cp2: 1450,
      sp2: 1550,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    prodRef.update({
      name: "Gold Flake Kings 10s",
      sp2: 1580,
      updatedAt: new Date(),
    })
  );

  const partyRef = userDoc.collection("parties").doc("party_edit_1");
  await assertSucceeds(
    partyRef.set({
      userId: "alice_uid",
      name: "Metro Traders",
      partyType: "SUPPLIER",
      routeDay: "TUE",
      balance: 0,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    partyRef.update({
      name: "Metro Wholesale Traders",
      routeDay: "WED",
      updatedAt: new Date(),
    })
  );
});

test("3rd-person staff can lookup shopCode, request PENDING join, cannot self-approve, and reads workspace after Boss approves", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const staffDb = testEnv.authenticatedContext("staff_uid_99").firestore(DB_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").set({
      userId: "alice_uid",
      shopCode: "SHOP99",
      bossPin: "4321",
      businessName: "Alice Wholesale",
      ownerName: "Alice",
      language: "EN",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    aliceDb.collection("shopCodes").doc("SHOP99").set({
      ownerUid: "alice_uid",
      businessName: "Alice Wholesale",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").collection("products").doc("p_sec").set({
      userId: "alice_uid",
      name: "Parle-G",
      category: "Biscuits",
      itemCode: 201,
      unitLevels: 1,
      unit1Name: "Pc",
      unit1PerUnit2: 1,
      unit2PerUnit3: 1,
      unit3PerUnit4: 1,
      stockTotalPieces: 50,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // 3rd-person user can resolve shopCode by get (but list is denied)
  await assertSucceeds(staffDb.collection("shopCodes").doc("SHOP99").get());
  await assertFails(staffDb.collection("shopCodes").get());

  // 3rd-person user CANNOT self-approve on memberLinks
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_99").set({
      userId: "alice_uid",
      authUid: "staff_uid_99",
      name: "Sneaky Staff",
      role: "BILLING",
      verificationStatus: "APPROVED",
      allowedScreens: ["DASHBOARD"],
      isActive: true,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // 3rd-person user CAN submit PENDING request with empty allowedScreens
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_99").set({
      userId: "alice_uid",
      authUid: "staff_uid_99",
      name: "Ravi Billing",
      email: "ravi@shop.com",
      role: "BILLING",
      verificationStatus: "PENDING",
      allowedScreens: [],
      isActive: true,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // While PENDING, 3rd-person user CANNOT read owner products
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("products").get()
  );

  // Boss approves the memberLink
  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_99").update({
      verificationStatus: "APPROVED",
      allowedScreens: ["SALES", "STOCK"],
      updatedAt: new Date(),
    })
  );

  // Now approved 3rd-person user CAN read owner products
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("products").get()
  );

  // Approved member can create a bill, edit it, and increment billCounterSale
  const txnRef = aliceDb.collection("users").doc("alice_uid").collection("transactions").doc("txn_edit_1");
  await assertSucceeds(
    txnRef.set({
      userId: "alice_uid",
      type: "SALE",
      billNumber: "INV-001",
      billDateMs: Date.now(),
      creditDays: 0,
      dueDateMs: Date.now(),
      partyId: "",
      partyName: "Cash Counter",
      paymentMode: "CASH",
      paymentStatus: "PAID",
      totalAmount: 100,
      paidAmount: 100,
      udharAmount: 0,
      totalProfit: 20,
      lineItemsJson: "[]",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("transactions").doc("txn_edit_1").update({
      billNumber: "INV-001",
      totalAmount: 150,
      paidAmount: 150,
      udharAmount: 0,
      totalProfit: 30,
      paymentStatus: "PAID",
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").update({
      billCounterSale: 2,
      updatedAt: new Date(),
    })
  );
});

test("product accepts openingStockPieces and lowStockAlertLevel 1..4 but rejects 5", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const productsRef = aliceDb.collection("users").doc("alice_uid").collection("products");

  await assertSucceeds(
    productsRef.doc("prod_alert_2").set({
      userId: "alice_uid",
      name: "Gold Flake",
      category: "Tobacco",
      itemCode: 105,
      unitLevels: 2,
      unit1Name: "Pkt",
      unit2Name: "Ctn",
      unit1PerUnit2: 10,
      unit2PerUnit3: 1,
      unit3PerUnit4: 1,
      stockTotalPieces: 50,
      openingStockPieces: 50,
      lowStockAlertLevel: 2,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertFails(
    productsRef.doc("prod_alert_bad").set({
      userId: "alice_uid",
      name: "Bad Alert",
      category: "Tobacco",
      itemCode: 106,
      unitLevels: 2,
      unit1Name: "Pkt",
      unit1PerUnit2: 10,
      unit2PerUnit3: 1,
      unit3PerUnit4: 1,
      stockTotalPieces: 50,
      openingStockPieces: 50,
      lowStockAlertLevel: 5,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
});

test("unitTemplates CRUD and BusinessProfile bossEmail/bossPasswordHash enforce RBAC and schema bounds", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext("bob_uid").firestore(DB_ID);
  const staffDb = testEnv.authenticatedContext("staff_uid_1").firestore(DB_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").set({
      userId: "alice_uid",
      shopCode: "SHOP88",
      bossPin: "9876",
      bossEmail: "boss@alice.in",
      bossPasswordHash: "sha256_hash_value_here",
      businessName: "Alice Distributors",
      ownerName: "Alice",
      language: "EN",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // Staff submits PENDING join request, then Boss approves staff_uid_1
  const memberLinkRef = staffDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_1");
  await assertSucceeds(
    memberLinkRef.set({
      userId: "alice_uid",
      authUid: "staff_uid_1",
      name: "Approved Staff",
      role: "INVENTORY",
      verificationStatus: "PENDING",
      allowedScreens: [],
      isActive: true,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_1").update({
      verificationStatus: "APPROVED",
      allowedScreens: ["STOCK"],
      updatedAt: new Date(),
    })
  );

  const tmplRef = aliceDb.collection("users").doc("alice_uid").collection("unitTemplates").doc("tmpl_1");
  await assertSucceeds(
    tmplRef.set({
      userId: "alice_uid",
      name: "Biscuit 24x12",
      unitLevels: 3,
      unit1Name: "Pc",
      unit2Name: "Pkt",
      unit3Name: "Ctn",
      unit4Name: "Master",
      unit1PerUnit2: 24,
      unit2PerUnit3: 12,
      unit3PerUnit4: 5,
      defaultAlertLevel: 2,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // Invalid unitLevels > 4 must fail
  await assertFails(
    aliceDb.collection("users").doc("alice_uid").collection("unitTemplates").doc("tmpl_bad").set({
      userId: "alice_uid",
      name: "Bad 5 Level",
      unitLevels: 5,
      unit1Name: "Pc",
      unit1PerUnit2: 10,
      unit2PerUnit3: 10,
      unit3PerUnit4: 10,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // Approved staff can read & update unitTemplates, cannot delete
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("unitTemplates").doc("tmpl_1").get()
  );
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("unitTemplates").doc("tmpl_1").update({
      name: "Biscuit 24x12 Updated",
      updatedAt: new Date(),
    })
  );
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("unitTemplates").doc("tmpl_1").delete()
  );

  // Unauthorized 3rd-party Bob denied
  await assertFails(
    bobDb.collection("users").doc("alice_uid").collection("unitTemplates").get()
  );

  // Owner can delete
  await assertSucceeds(tmplRef.delete());
});

test("owner manages StaffMember salary fields and staffExpenses; approved staff can add itemCodeRanges but cannot change bossPin or read payroll", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const staffDb = testEnv.authenticatedContext("staff_uid_pay").firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext("bob_uid").firestore(DB_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").set({
      userId: "alice_uid",
      shopCode: "SHOP77",
      bossPin: "1122",
      businessName: "Alice Traders",
      ownerName: "Alice",
      language: "EN",
      itemCodeRanges: ["1-99:High Selling", "101-199:Tobacco"],
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // Register and approve staff_uid_pay
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_pay").set({
      userId: "alice_uid",
      authUid: "staff_uid_pay",
      name: "Suresh",
      role: "INVENTORY",
      verificationStatus: "PENDING",
      allowedScreens: [],
      isActive: true,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_pay").update({
      verificationStatus: "APPROVED",
      allowedScreens: ["STOCK", "PURCHASE"],
      updatedAt: new Date(),
    })
  );

  // Approved staff CAN update itemCodeRanges (custom categories) on owner profile
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").update({
      itemCodeRanges: ["1-99:High Selling", "101-199:Tobacco", "501-599:Cold Drinks"],
      updatedAt: new Date(),
    })
  );

  // Approved staff CANNOT change bossPin or shopCode
  await assertFails(
    staffDb.collection("users").doc("alice_uid").update({
      bossPin: "9999",
      updatedAt: new Date(),
    })
  );
  await assertFails(
    staffDb.collection("users").doc("alice_uid").update({
      shopCode: "HACKED",
      updatedAt: new Date(),
    })
  );

  // Owner saves StaffMember with salary fields
  const staffDoc = aliceDb.collection("users").doc("alice_uid").collection("staff").doc("st_suresh");
  await assertSucceeds(
    staffDoc.set({
      userId: "alice_uid",
      name: "Suresh",
      role: "INVENTORY",
      isActive: true,
      monthlySalary: 15000,
      salaryStartDateMs: Date.now() - 100 * 86400000,
      absentDays: 4,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // Owner creates & updates staffExpense (ADVANCE -> settled = true)
  const expRef = aliceDb.collection("users").doc("alice_uid").collection("staffExpenses").doc("exp_1");
  await assertSucceeds(
    expRef.set({
      userId: "alice_uid",
      staffId: "st_suresh",
      staffName: "Suresh",
      entryType: "ADVANCE",
      amount: 2000,
      note: "Cash advance for family",
      entryDateMs: Date.now(),
      settled: false,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  await assertSucceeds(
    expRef.update({
      settled: true,
      updatedAt: new Date(),
    })
  );

  // Invalid entryType must fail
  await assertFails(
    aliceDb.collection("users").doc("alice_uid").collection("staffExpenses").doc("exp_bad").set({
      userId: "alice_uid",
      staffId: "st_suresh",
      staffName: "Suresh",
      entryType: "BONUS_INVALID",
      amount: 500,
      settled: false,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // Non-owner (staff and Bob) cannot read or write owner's staffExpenses payroll ledger
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("staffExpenses").get()
  );
  await assertFails(
    bobDb.collection("users").doc("alice_uid").collection("staffExpenses").get()
  );

  // Owner can delete staffExpense
  await assertSucceeds(expRef.delete());
});

test("staffAttendance, Boss-only shopDocuments vault, linkedPartyId, and staff GOODS auto-deduction enforce strict RBAC", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const staffDb = testEnv.authenticatedContext("staff_uid_vault").firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext("bob_uid").firestore(DB_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").set({
      userId: "alice_uid",
      shopCode: "SHOP55",
      bossPin: "5566",
      businessName: "Alice Wholesale Hub",
      ownerName: "Alice",
      language: "EN",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // Register & approve staff_uid_vault
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_vault").set({
      userId: "alice_uid",
      authUid: "staff_uid_vault",
      name: "Kiran Sales",
      role: "BILLING",
      verificationStatus: "PENDING",
      allowedScreens: [],
      isActive: true,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_vault").update({
      verificationStatus: "APPROVED",
      allowedScreens: ["SALES", "STOCK"],
      updatedAt: new Date(),
    })
  );

  // 1) Staff with linkedPartyId
  const staffRef = aliceDb.collection("users").doc("alice_uid").collection("staff").doc("st_kiran");
  await assertSucceeds(
    staffRef.set({
      userId: "alice_uid",
      name: "Kiran Sales",
      role: "BILLING",
      isActive: true,
      monthlySalary: 18000,
      linkedPartyId: "party_staff_kiran",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // 2) Owner CRUD on staffAttendance (Auto-Present exceptions)
  const attRef = aliceDb.collection("users").doc("alice_uid").collection("staffAttendance").doc("st_kiran_2026-11-18");
  await assertSucceeds(
    attRef.set({
      userId: "alice_uid",
      staffId: "st_kiran",
      dateKey: "2026-11-18",
      dateMs: Date.now(),
      status: "HALF_DAY",
      note: "Left at 2pm",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  await assertSucceeds(
    attRef.update({
      status: "ABSENT",
      note: "Full day leave",
      updatedAt: new Date(),
    })
  );
  // Invalid status rejected
  await assertFails(
    aliceDb.collection("users").doc("alice_uid").collection("staffAttendance").doc("st_kiran_2026-11-19").set({
      userId: "alice_uid",
      staffId: "st_kiran",
      dateKey: "2026-11-19",
      dateMs: Date.now(),
      status: "SUPER_HOLIDAY",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  // Approved staff and Bob strictly denied from staffAttendance
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("staffAttendance").get()
  );
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("staffAttendance").doc("st_kiran_2026-11-18").update({
      status: "PRESENT",
      updatedAt: new Date(),
    })
  );
  await assertFails(
    bobDb.collection("users").doc("alice_uid").collection("staffAttendance").get()
  );

  // 3) Boss-only Synced Cloud shopDocuments Vault
  const docRef = aliceDb.collection("users").doc("alice_uid").collection("shopDocuments").doc("doc_gst_1");
  await assertSucceeds(
    docRef.set({
      userId: "alice_uid",
      title: "GST Registration Certificate",
      category: "GST",
      fileName: "gst_cert.pdf",
      mimeType: "application/pdf",
      fileSizeBytes: 12000,
      fileBase64: "JVBERi0xLjQK",
      expiryDateMs: 0,
      notes: "Primary shop GST",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  // Oversized fileBase64 (> 950,000 chars) / fileSizeBytes (> 750,000) rejected
  await assertFails(
    aliceDb.collection("users").doc("alice_uid").collection("shopDocuments").doc("doc_too_big").set({
      userId: "alice_uid",
      title: "Huge Scan",
      category: "OTHER",
      fileName: "huge.jpg",
      mimeType: "image/jpeg",
      fileSizeBytes: 750001,
      fileBase64: "A".repeat(950010),
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  // Approved Staff strictly DENIED read/write/delete on Boss-only shopDocuments!
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("shopDocuments").get()
  );
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("shopDocuments").doc("doc_gst_1").get()
  );
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("shopDocuments").doc("doc_staff_hack").set({
      userId: "alice_uid",
      title: "Injected",
      category: "OTHER",
      fileName: "a.jpg",
      mimeType: "image/jpeg",
      fileSizeBytes: 100,
      fileBase64: "AAAA",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  await assertFails(
    bobDb.collection("users").doc("alice_uid").collection("shopDocuments").get()
  );

  // 4) Approved Staff CAN create an unsettled GOODS auto-deduction when billing a staff-linked customer,
  //    but CANNOT create ADVANCE or settled entries!
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("staffExpenses").doc("exp_goods_1").set({
      userId: "alice_uid",
      staffId: "st_kiran",
      staffName: "Kiran Sales",
      entryType: "GOODS",
      amount: 450,
      note: "Auto-linked from Sale INV-012",
      entryDateMs: Date.now(),
      settled: false,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("staffExpenses").doc("exp_adv_hack").set({
      userId: "alice_uid",
      staffId: "st_kiran",
      staffName: "Kiran Sales",
      entryType: "ADVANCE",
      amount: 5000,
      entryDateMs: Date.now(),
      settled: false,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // Owner cleanup succeeds
  await assertSucceeds(attRef.delete());
  await assertSucceeds(docRef.delete());
});

test("Product weightMinGrams and KhataParty gstNumber create/update rules behave accurately", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const userDoc = aliceDb.collection("users").doc("alice_uid");

  const weightRef = userDoc.collection("products").doc("prod_sugar_50kg");
  await assertSucceeds(
    weightRef.set({
      userId: "alice_uid",
      name: "Moti Sugar 50Kg Bag",
      category: "Grocery & Oil",
      itemCode: 305,
      unitLevels: 4,
      unit1Name: "g",
      unit2Name: "100g",
      unit3Name: "Kg",
      unit4Name: "Bag",
      unit1PerUnit2: 100,
      unit2PerUnit3: 10,
      unit3PerUnit4: 50,
      isWeightBased: true,
      weightMinGrams: 100,
      stockTotalPieces: 500000,
      mrp1: 0.05,
      mrp2: 5.0,
      mrp3: 50.0,
      mrp4: 2500.0,
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  // Can switch from Kirana 100g min to Spice 1g min
  await assertSucceeds(
    weightRef.update({
      weightMinGrams: 1,
      updatedAt: new Date(),
    })
  );

  // Invalid weightMinGrams rejected
  await assertFails(
    weightRef.update({
      weightMinGrams: 5000,
      updatedAt: new Date(),
    })
  );

  const partyRef = userDoc.collection("parties").doc("party_gst_edit");
  await assertSucceeds(
    partyRef.set({
      userId: "alice_uid",
      name: "Mahavir Kirana Agency",
      phone: "9876543210",
      partyType: "SUPPLIER",
      routeDay: "MON",
      balance: -12000,
      address: "Subzi Mandi",
      gstNumber: "08AAECM1234F1Z5",
      createdAt: new Date(),
      updatedAt: new Date(),
    })
  );

  await assertSucceeds(
    partyRef.update({
      name: "Mahavir Kirana Distributors",
      gstNumber: "27AAECM1234F1Z5",
      address: "New Mandi Yard",
      updatedAt: new Date(),
    })
  );

  // Overly long gstNumber rejected
  await assertFails(
    partyRef.update({
      gstNumber: "A".repeat(26),
      updatedAt: new Date(),
    })
  );
});

test("stockExchanges, returnNotes, and strictly Boss-only financeVault enforce RBAC and validation", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const staffDb = testEnv.authenticatedContext("staff_uid_ops").firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext("bob_uid").firestore(DB_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").set({
      userId: "alice_uid",
      shopCode: "SHOP88",
      bossPin: "8899",
      businessName: "Alice Wholesale Traders",
      ownerName: "Alice",
      language: "EN",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_ops").set({
      userId: "alice_uid",
      authUid: "staff_uid_ops",
      name: "Ramesh Counter",
      role: "BILLING",
      verificationStatus: "PENDING",
      allowedScreens: [],
      isActive: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_ops").update({
      verificationStatus: "APPROVED",
      allowedScreens: ["SALES", "STOCK"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 1) Stock Exchange: approved staff can create & settle, only owner can delete
  const exRef = aliceDb.collection("users").doc("alice_uid").collection("stockExchanges").doc("ex_1");
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("stockExchanges").doc("ex_1").set({
      userId: "alice_uid",
      direction: "TAKEN_FROM_OTHER",
      counterpartyShopName: "Shree Ganesh Traders",
      counterpartyPhone: "9876543210",
      productId: "prod_1",
      productName: "Parle-G 5Rs",
      itemCode: 101,
      unitLevel: 2,
      unitName: "Pkt",
      quantity: 5,
      piecesPerUnit: 24,
      totalPieces: 120,
      settledPieces: 0,
      unitValueInr: 100,
      totalValueInr: 500,
      settledCashInr: 0,
      status: "OPEN",
      exchangeDateMs: Date.now(),
      dueDateMs: 0,
      notes: "Urgent counter shortage",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("stockExchanges").doc("ex_1").update({
      settledPieces: 120,
      status: "SETTLED_GOODS",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("stockExchanges").doc("ex_1").delete()
  );
  await assertFails(
    bobDb.collection("users").doc("alice_uid").collection("stockExchanges").get()
  );
  await assertSucceeds(exRef.delete());

  // 2) Return Notes (Credit Note / Debit Note): approved staff can create, update is immutable, owner can delete
  const rnRef = aliceDb.collection("users").doc("alice_uid").collection("returnNotes").doc("rn_1");
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("returnNotes").doc("rn_1").set({
      userId: "alice_uid",
      noteType: "SALES_RETURN",
      noteNumber: "CN-001",
      linkedTxnId: "txn_1",
      linkedBillNumber: "INV-001",
      partyId: "party_1",
      partyName: "Mahesh Kirana",
      refundMode: "KHATA_ADJUST",
      totalAmount: 450,
      noteDateMs: Date.now(),
      reason: "Damaged outer carton",
      staffName: "Ramesh Counter",
      itemsSummary: "3 Pkt Parle-G",
      lineItemsJson: "[]",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(rnRef.update({ totalAmount: 999 }));
  await assertFails(bobDb.collection("users").doc("alice_uid").collection("returnNotes").get());
  await assertSucceeds(rnRef.delete());

  // 3) Boss-only Finance Vault (Bank Accounts & Credit/Debit Cards): STRICT Owner-only!
  const vaultRef = aliceDb.collection("users").doc("alice_uid").collection("financeVault").doc("vault_1");
  await assertSucceeds(
    vaultRef.set({
      userId: "alice_uid",
      itemType: "CREDIT_CARD",
      institutionName: "HDFC Millennia",
      holderName: "Alice Trader",
      numberOrAccount: "4321567890123456",
      ifscOrExpiry: "09/29",
      branchOrCvv: "884",
      pinCode: "4512",
      upiId: "",
      creditLimit: 150000,
      billingDay: 15,
      dueDay: 5,
      notes: "Supplier GST card",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    vaultRef.update({
      creditLimit: 200000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Approved staff and outsiders MUST be denied read/write/delete on financeVault!
  await assertFails(staffDb.collection("users").doc("alice_uid").collection("financeVault").get());
  await assertFails(staffDb.collection("users").doc("alice_uid").collection("financeVault").doc("vault_1").get());
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("financeVault").doc("vault_hack").set({
      userId: "alice_uid",
      itemType: "BANK_ACCOUNT",
      institutionName: "Fake Bank",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc("alice_uid").collection("financeVault").get());
  await assertSucceeds(vaultRef.delete());
});

test("couponBatches CRUD, transaction coupon/excessAdvance fields, and multi-item stockExchanges enforce RBAC", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const staffDb = testEnv.authenticatedContext("staff_uid_cpn").firestore(DB_ID);
  const bobDb = testEnv.authenticatedContext("bob_uid").firestore(DB_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").set({
      userId: "alice_uid",
      shopCode: "SHOP33",
      bossPin: "3344",
      businessName: "Alice Supermart",
      ownerName: "Alice",
      language: "EN",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_cpn").set({
      userId: "alice_uid",
      authUid: "staff_uid_cpn",
      name: "Meena Counter",
      role: "BILLING",
      verificationStatus: "PENDING",
      allowedScreens: [],
      isActive: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_cpn").update({
      verificationStatus: "APPROVED",
      allowedScreens: ["SALES"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Transaction with coupon deduction and overpayment excessAdvanceAmount
  const txnRef = aliceDb.collection("users").doc("alice_uid").collection("transactions").doc("txn_cpn_1");
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("transactions").doc("txn_cpn_1").set({
      userId: "alice_uid",
      type: "SALE",
      billNumber: "SL-901",
      billDateMs: Date.now(),
      creditDays: 0,
      dueDateMs: Date.now(),
      partyId: "party_1",
      partyName: "Om Traders",
      paymentMode: "CASH",
      paymentStatus: "PAID",
      totalAmount: 900,
      paidAmount: 1000,
      udharAmount: 0,
      couponAmount: 100,
      couponNote: "Parle Cash Coupon x4",
      excessAdvanceAmount: 100,
      totalProfit: 150,
      lineItemsJson: "[]",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    txnRef.update({
      couponAmount: 50,
      excessAdvanceAmount: 50,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Multi-item Stock Exchange with itemsSummary & itemsJson
  const multiExRef = aliceDb.collection("users").doc("alice_uid").collection("stockExchanges").doc("ex_multi_1");
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("stockExchanges").doc("ex_multi_1").set({
      userId: "alice_uid",
      direction: "GIVEN_TO_OTHER",
      counterpartyShopName: "Laxmi Mart",
      counterpartyPhone: "9898989898",
      productId: "p1",
      productName: "Sugar +1",
      itemCode: 301,
      unitLevel: 2,
      unitName: "Kg",
      quantity: 15,
      piecesPerUnit: 1,
      totalPieces: 15,
      settledPieces: 0,
      unitValueInr: 45,
      totalValueInr: 675,
      settledCashInr: 0,
      status: "OPEN",
      exchangeDateMs: Date.now(),
      dueDateMs: 0,
      notes: "Nil bill challan",
      itemsSummary: "10 Kg Sugar, 5 Ctn Parle-G",
      itemsJson: "[]",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(multiExRef.delete());

  // Coupon Batches CRUD: staff can create & update checklist, outsider denied, only owner can delete
  const cpnRef = aliceDb.collection("users").doc("alice_uid").collection("couponBatches").doc("cpn_1");
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("couponBatches").doc("cpn_1").set({
      userId: "alice_uid",
      title: "Britannia Rs 20 Cash Coupons",
      faceValueInr: 20,
      couponCount: 50,
      serialPrefix: "BRT-",
      startSerial: 1,
      checkedIndicesJson: "[0,1,2]",
      notes: "Verified at counter",
      staffName: "Meena Counter",
      countedAtMs: Date.now(),
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("couponBatches").doc("cpn_1").update({
      checkedIndicesJson: "[0,1,2,3,4]",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    staffDb.collection("users").doc("alice_uid").collection("couponBatches").doc("cpn_1").delete()
  );
  await assertFails(
    bobDb.collection("users").doc("alice_uid").collection("couponBatches").get()
  );
  await assertSucceeds(cpnRef.delete());
});

test("multi-denomination couponBatches linesJson, khataEntries entryDateMs, and FIFO bill updates succeed", async () => {
  const aliceDb = testEnv.authenticatedContext("alice_uid").firestore(DB_ID);
  const staffDb = testEnv.authenticatedContext("staff_uid_fifo").firestore(DB_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").set({
      userId: "alice_uid",
      shopCode: "SHOP99",
      bossPin: "9900",
      businessName: "Alice FIFO Traders",
      ownerName: "Alice",
      language: "EN",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_fifo").set({
      userId: "alice_uid",
      authUid: "staff_uid_fifo",
      name: "Vikas Cashier",
      role: "BILLING",
      verificationStatus: "PENDING",
      allowedScreens: [],
      isActive: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc("alice_uid").collection("memberLinks").doc("staff_uid_fifo").update({
      verificationStatus: "APPROVED",
      allowedScreens: ["SALES", "KHATA"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 1) Multi-denomination plain coupon receipt (>5000 pieces allowed, linesJson allowed)
  const multiCpnRef = aliceDb.collection("users").doc("alice_uid").collection("couponBatches").doc("cpn_multi_1");
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("couponBatches").doc("cpn_multi_1").set({
      userId: "alice_uid",
      title: "XYZ Company Coupons",
      faceValueInr: 45,
      couponCount: 6000,
      serialPrefix: "",
      startSerial: 1,
      checkedIndicesJson: "[]",
      linesJson: "[{\"face\":10,\"count\":2000},{\"face\":25,\"count\":4000}]",
      notes: "Counter receipt",
      staffName: "Vikas Cashier",
      countedAtMs: Date.now(),
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("couponBatches").doc("cpn_multi_1").update({
      linesJson: "[{\"face\":10,\"count\":2000},{\"face\":25,\"count\":4000},{\"face\":50,\"count\":500}]",
      couponCount: 6500,
      faceValueInr: 22.3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(multiCpnRef.delete());

  // 2) khataEntries with entryDateMs + FIFO settlement transaction update
  const txnRef = aliceDb.collection("users").doc("alice_uid").collection("transactions").doc("txn_fifo_1");
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("transactions").doc("txn_fifo_1").set({
      userId: "alice_uid",
      type: "SALE",
      billNumber: "SL-101",
      billDateMs: Date.now() - 86400000 * 3,
      creditDays: 7,
      dueDateMs: Date.now() + 86400000 * 4,
      partyId: "party_abc",
      partyName: "ABC Customer",
      paymentMode: "UDHAR",
      paymentStatus: "PENDING",
      totalAmount: 12000,
      paidAmount: 0,
      udharAmount: 12000,
      totalProfit: 1200,
      lineItemsJson: "[]",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("transactions").doc("txn_fifo_1").update({
      paidAmount: 12000,
      udharAmount: 0,
      paymentStatus: "PAID",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    staffDb.collection("users").doc("alice_uid").collection("khataEntries").doc("ke_fifo_1").set({
      userId: "alice_uid",
      partyId: "party_abc",
      partyName: "ABC Customer",
      entryType: "PAYMENT_RECEIVED",
      amount: 30000,
      note: "Day 5 cash [FIFO:SL-101=12000]",
      entryDateMs: Date.now(),
      staffName: "Vikas Cashier",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(txnRef.delete());
});

