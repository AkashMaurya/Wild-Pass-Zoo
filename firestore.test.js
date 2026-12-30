const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Maya Explorer",
    email: "maya@example.com",
    preferredLanguage: "en",
    musicEnabled: true,
    musicVolume: 0.7,
    autoZoneMusic: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write any user path", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("passes").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("orders").get());
});

test("Owner can create and partially update profile; rejects bad language, ghost field, future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfile(ALICE_UID, created)));
  await assertSucceeds(profileRef.get());
  await assertSucceeds(
    profileRef.update({
      preferredLanguage: "ar",
      musicVolume: 0.5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Unsupported language fails
  await assertFails(
    profileRef.update({
      preferredLanguage: "xx",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    profileRef.update({
      musicVolume: 0.4,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Ghost field / @DocumentId 'id' fails on create
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, created))
  );
  await assertFails(
    aliceDb.collection("users").doc("extra_user").set({
      ...validProfile("extra_user", created),
      isAdmin: true,
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's profile, cart, passes, orders, and tracked animals", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts));
    await db.collection("users").doc(ALICE_UID).collection("cart").doc("dinosaurs").set({
      categoryId: "dinosaurs",
      adultCount: 2,
      childCount: 1,
      familyCount: 0,
      visitDate: "2026-12-30",
      sampleUnitPriceCents: 2800,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(ALICE_UID).collection("trackedAnimals").doc("rex_01").set({
      animalId: "rex_01",
      zoneId: "dino_valley",
      categoryId: "dinosaurs",
      pinnedAt: ts,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("passes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("trackedAnimals").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cart").doc("dinosaurs").delete()
  );
});

test("Cart, free booking pass, receipt, and tracked animal flows match Kotlin payloads and constraints", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);
  const ts = new Date(Date.now() - 5000);

  // Cart item valid create & partial update
  const cartRef = userRef.collection("cart").doc("dinosaurs");
  await assertSucceeds(
    cartRef.set({
      categoryId: "dinosaurs",
      adultCount: 1,
      childCount: 2,
      familyCount: 0,
      visitDate: "2026-12-31",
      sampleUnitPriceCents: 2800,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    cartRef.update({
      adultCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Zero total tickets rejected
  await assertFails(
    cartRef.update({
      adultCount: 0,
      childCount: 0,
      familyCount: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // BookedPass valid create & cancel lock
  const passRef = userRef.collection("passes").doc("pass_dino_01");
  await assertSucceeds(
    passRef.set({
      categoryId: "dinosaurs",
      passCode: "WP-2026-DINO-8421",
      visitDate: "2026-12-31",
      adultCount: 2,
      childCount: 2,
      familyCount: 0,
      gateName: "Amber Valley Gate A",
      sampleValueCents: 8400,
      guestName: "Maya Explorer",
      bookedVia: "voice",
      status: "ACTIVE",
      bookedAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    passRef.update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Cannot revive a cancelled pass (terminal state lock)
  await assertFails(
    passRef.update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // BookingReceipt enforces amountDueCents == 0 and complimentary_demo mode
  const orderRef = userRef.collection("orders").doc("order_01");
  await assertSucceeds(
    orderRef.set({
      receiptCode: "REC-2026-9012",
      guestName: "Maya Explorer",
      visitDate: "2026-12-31",
      categorySummary: "Dinosaurs x4",
      categoryIds: ["dinosaurs"],
      totalTickets: 4,
      sampleSubtotalCents: 8400,
      amountDueCents: 0,
      bookingMode: "complimentary_demo",
      bookedVia: "voice",
      status: "CONFIRMED",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  // Reject non-zero amountDueCents
  await assertFails(
    userRef.collection("orders").doc("order_02").set({
      receiptCode: "REC-2026-9999",
      guestName: "Maya Explorer",
      visitDate: "2026-12-31",
      categorySummary: "Dinosaurs x1",
      categoryIds: ["dinosaurs"],
      totalTickets: 1,
      sampleSubtotalCents: 2800,
      amountDueCents: 2800,
      bookingMode: "complimentary_demo",
      bookedVia: "touch",
      status: "CONFIRMED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Tracked animal create/list/delete (no update)
  const trackRef = userRef.collection("trackedAnimals").doc("lion_01");
  await assertSucceeds(
    trackRef.set({
      animalId: "lion_01",
      zoneId: "savanna_plains",
      categoryId: "big_cats",
      pinnedAt: ts,
    })
  );
  await assertSucceeds(userRef.collection("trackedAnimals").get());
  await assertFails(trackRef.update({ zoneId: "dino_valley" }));
  await assertSucceeds(trackRef.delete());

  // List queries on empty/populated user subcollections succeed for owner
  await assertSucceeds(userRef.collection("passes").get());
  await assertSucceeds(userRef.collection("orders").get());
  await assertSucceeds(userRef.collection("cart").get());
});
