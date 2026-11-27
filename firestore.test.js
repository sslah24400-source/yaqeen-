const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_owner_1";
const ADMIN_EMAIL = "sslah24400@gmail.com";
const ALICE_UID = "customer_alice_1";
const BOB_UID = "customer_bob_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProductPayload(ownerId, now) {
  return {
    ownerId,
    nameAr: "بطارية ليثيوم 48V 20Ah أصلية",
    subtitleAr: "خلايا عالية الكثافة + نظام حماية BMS",
    categoryId: "batteries",
    priceUsd: 185,
    voltageTag: "48V",
    specHighlight: "مدى 65-80 كم",
    compatibility: "محركات 500W حتى 1200W",
    warrantyMonths: 12,
    rating: 4.9,
    reviewCount: 136,
    stockCount: 6,
    descriptionAr: "بطارية ليثيوم قوية مع حماية ذكية",
    specsSerialized: "الجهد::48V;;السعة::20Ah",
    featured: true,
    active: true,
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("products").where("active", "==", true).get());
  await assertFails(unauthDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(unauthDb.collection("chats").doc(ALICE_UID).collection("messages").get());
});

test("Store admin (verified owner email) can create, update, and delete products; spoofed email & customers cannot", async () => {
  const past = new Date(Date.now() - 2000);
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const customerDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();

  // Verified admin creates product (without @DocumentId 'id')
  await assertSucceeds(
    adminDb.collection("products").doc("bat_custom_1").set(validProductPayload(ADMIN_UID, past))
  );

  // Reject spoofed unverified email
  await assertFails(
    spoofedDb.collection("products").doc("bat_spoof").set(validProductPayload("spoof_uid", past))
  );

  // Reject customer product creation
  await assertFails(
    customerDb.collection("products").doc("bat_cust").set(validProductPayload(ALICE_UID, past))
  );

  // Reject extra 'id' key or future timestamp
  await assertFails(
    adminDb.collection("products").doc("bat_bad_id").set({
      ...validProductPayload(ADMIN_UID, past),
      id: "bat_bad_id",
    })
  );
  await assertFails(
    adminDb.collection("products").doc("bat_future").set(
      validProductPayload(ADMIN_UID, new Date(Date.now() + 60000))
    )
  );

  // Verified admin partial update succeeds; createdAt immutable
  await assertSucceeds(
    adminDb.collection("products").doc("bat_custom_1").update({
      priceUsd: 175,
      stockCount: 10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    adminDb.collection("products").doc("bat_custom_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Customer can list active products (matching rule) and get single active product, but unfiltered list fails
  await assertSucceeds(customerDb.collection("products").where("active", "==", true).get());
  await assertSucceeds(customerDb.collection("products").doc("bat_custom_1").get());
  await assertFails(customerDb.collection("products").get());

  // Customer cannot delete product; admin can
  await assertFails(customerDb.collection("products").doc("bat_custom_1").delete());
  await assertSucceeds(adminDb.collection("products").doc("bat_custom_1").delete());
});

test("Cart and favorites enforce strict per-user isolation", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("bat_01").set({
      userId: ALICE_UID,
      productId: "bat_01",
      quantity: 2,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("bat_01").update({
      quantity: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").get()
  );

  // Cross-user cart access denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cart").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cart").doc("bat_01").delete()
  );

  // Favorites
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("bat_01").set({
      userId: ALICE_UID,
      productId: "bat_01",
      createdAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );
});

test("Orders allow customer create & scoped query, and admin status update only", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    aliceDb.collection("orders").doc("order_1").set({
      userId: ALICE_UID,
      orderCode: "VB-12345",
      customerName: "علي حسن",
      phone: "07701234567",
      address: "بغداد - الكرادة",
      paymentMethod: "الدفع عند الاستلام",
      itemsSummary: "بطارية 48V (×1)",
      itemCount: 1,
      subtotalAmount: 185,
      deliveryFee: 0,
      discountAmount: 0,
      totalAmount: 185,
      status: "قيد التجهيز",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Scoped customer query succeeds; unfiltered query fails for customer
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());

  // Bob cannot read Alice's order
  await assertFails(bobDb.collection("orders").doc("order_1").get());

  // Customer cannot self-update order status; Admin can
  await assertFails(
    aliceDb.collection("orders").doc("order_1").update({
      status: "تم التسليم",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("orders").doc("order_1").update({
      status: "تم الشحن",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Chats allow customer messages as USER and admin replies as SUPPORT, blocking impersonation", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    aliceDb.collection("chats").doc(ALICE_UID).set({
      userId: ALICE_UID,
      customerName: "علي",
      lastMessage: "هل الشاحن متوفر؟",
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").doc(ALICE_UID).collection("messages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderRole: "USER",
      text: "هل الشاحن 54.6V متوفر؟",
      attachedProductId: "chg_01",
      createdAt: now,
    })
  );

  // Customer cannot impersonate SUPPORT
  await assertFails(
    aliceDb.collection("chats").doc(ALICE_UID).collection("messages").doc("msg_fake").set({
      senderId: ALICE_UID,
      senderRole: "SUPPORT",
      text: "خصم 90%",
      createdAt: now,
    })
  );

  // Bob cannot read Alice's chat
  await assertFails(
    bobDb.collection("chats").doc(ALICE_UID).collection("messages").get()
  );

  // Admin can reply as SUPPORT and list all chat threads
  await assertSucceeds(adminDb.collection("chats").get());
  await assertSucceeds(
    adminDb.collection("chats").doc(ALICE_UID).collection("messages").doc("msg_2").set({
      senderId: ADMIN_UID,
      senderRole: "SUPPORT",
      text: "نعم متوفر مع ضمان سنة.",
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("Store settings (social & direct links) are readable by signed-in users and writable only by admin", async () => {
  const now = new Date(Date.now() - 2000);
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const payload = {
    whatsappPhone: "+9647701234567",
    tiktokUrl: "https://www.tiktok.com/@voltbike",
    facebookUrl: "https://www.facebook.com/voltbike",
    directLinks: [{ title: "قناة التليكرام", url: "https://t.me/voltbike" }],
    updatedBy: ADMIN_UID,
    updatedAt: now,
  };

  // Unauthenticated and customer writes are denied
  await assertFails(unauthDb.collection("store_settings").doc("public").get());
  await assertFails(aliceDb.collection("store_settings").doc("public").set({
    ...payload,
    updatedBy: ALICE_UID,
  }));

  // Admin can create valid public settings
  await assertSucceeds(adminDb.collection("store_settings").doc("public").set(payload));

  // Signed-in customer can read public settings, cannot list collection
  await assertSucceeds(aliceDb.collection("store_settings").doc("public").get());
  await assertFails(aliceDb.collection("store_settings").get());

  // Reject dangerous URL scheme
  await assertFails(
    adminDb.collection("store_settings").doc("public").update({
      tiktokUrl: "javascript:alert(1)",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can save store bio, location, and Mastercard receiving info
  await assertSucceeds(
    adminDb.collection("store_settings").doc("public").update({
      storeAbout: "متجر فولت بايك لقطع غيار الدراجات الكهربائية",
      storeAddress: "بغداد - الكرادة",
      storeMapUrl: "https://maps.google.com/?q=33.3152,44.3661",
      payoutCardHolder: "صلاح محمد",
      payoutCardDisplay: "5399 **** **** 4421",
      payoutBankName: "ماستر كارد الرافدين",
      payoutNote: "أرسل رقم التحويل مع الطلب",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    adminDb.collection("store_settings").doc("public").update({
      storeMapUrl: "javascript:alert(1)",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Admin can update appLogoUrl & heroBannerUrl (HTTPS or data URI), rejects unsafe scheme
  await assertSucceeds(
    adminDb.collection("store_settings").doc("public").update({
      appLogoUrl: "data:image/jpeg;base64,/9j/4AAQSkZJRg==",
      heroBannerUrl: "https://example.com/ironbike-banner.jpg",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 50),
    })
  );
  await assertFails(
    adminDb.collection("store_settings").doc("public").update({
      appLogoUrl: "javascript:alert(1)",
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 25),
    })
  );
});

test("Categories CRUD and Announcements broadcast are admin-only writable and signed-in readable", async () => {
  const now = new Date(Date.now() - 2000);
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Categories
  await assertFails(unauthDb.collection("categories").get());
  await assertFails(
    aliceDb.collection("categories").doc("controllers").set({
      ownerId: ALICE_UID,
      nameAr: "عقول ودوائر",
      subtitleAr: "متحكمات سرعة",
      iconKey: "bolt",
      sortOrder: 4,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("categories").doc("controllers").set({
      ownerId: ADMIN_UID,
      nameAr: "عقول ودوائر",
      subtitleAr: "متحكمات سرعة",
      iconKey: "bolt",
      sortOrder: 4,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("categories").get());
  await assertSucceeds(
    adminDb.collection("products").doc("ctrl_1").set({
      ...validProductPayload(ADMIN_UID, now),
      categoryId: "controllers",
      priceUsd: 240000,
      oldPriceUsd: 280000,
      imageUrl: "data:image/jpeg;base64,/9j/4AAQSkZJRg==",
    })
  );
  await assertSucceeds(
    aliceDb.collection("orders").doc("order_iqd").set({
      userId: ALICE_UID,
      orderCode: "IB-99112",
      customerName: "علي حسن",
      phone: "07701234567",
      address: "بغداد - الكرادة",
      paymentMethod: "الدفع عند الاستلام",
      itemsSummary: "بطارية 48V (×1)",
      itemCount: 1,
      subtotalAmount: 240000,
      deliveryFee: 5000,
      discountAmount: 0,
      totalAmount: 245000,
      status: "قيد التجهيز",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("categories").doc("controllers").delete());
  await assertSucceeds(adminDb.collection("categories").doc("controllers").delete());

  // Announcements
  await assertFails(unauthDb.collection("announcements").get());
  await assertFails(
    aliceDb.collection("announcements").doc("ann_1").set({
      senderId: ALICE_UID,
      title: "إعلان مزيف",
      body: "تجربة غير مصرح بها",
      createdAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_1").set({
      senderId: ADMIN_UID,
      title: "وصول شحنة بطاريات جديدة",
      body: "خصم 10% اليوم على جميع بطاريات الليثيوم 48V",
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("announcements").get());
  await assertFails(aliceDb.collection("announcements").doc("ann_1").delete());
  await assertSucceeds(adminDb.collection("announcements").doc("ann_1").delete());
});

