const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_founder_1";
const BOB_UID = "bob_other_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("stages").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("setup_costs")
      .doc("cost_1")
      .set({
        userId: ALICE_UID,
        title: "GST Filing",
        amountInr: 1500,
        bucket: "LICENCES",
        paymentMode: "UPI",
        dateKey: "2026-12-03",
        notes: "",
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Owner can create, read, and update BusinessProfile; ghost field and immutable tampering fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      businessName: "Fin Tech Support LLP",
      founderName: "Hari",
      capitalBudgetInr: 500000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      businessName: "Fin Tech Support LLP India",
      capitalBudgetInr: 750000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject createdAt tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can CRUD business stages, daily tasks, daily activities, and setup costs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  // 1. Business Stage
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_gst")
      .set({
        userId: ALICE_UID,
        title: "GST Registration",
        authority: "GST Portal",
        status: "IN_PROGRESS",
        estimatedCostInr: 2500,
        dueDateKey: "2026-12-15",
        notes: "ARN submitted",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_gst")
      .update({
        status: "COMPLETED",
        updatedAt: updated,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stages").get()
  );

  // 2. Daily Task
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("daily_tasks")
      .doc("task_1")
      .set({
        userId: ALICE_UID,
        title: "Visit municipal office for trade licence",
        dateKey: "2026-12-04",
        completed: false,
        timeSlot: "10:30 AM",
        notes: "Carry lease agreement copy",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("daily_tasks")
      .doc("task_1")
      .update({
        completed: true,
        updatedAt: updated,
      })
  );

  // 3. Daily Activity
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("daily_activities")
      .doc("act_1")
      .set({
        userId: ALICE_UID,
        title: "Met CA for LLP deed review",
        details: "Finalized partner capital ratio and DSC filing steps.",
        dateKey: "2026-12-03",
        focusState: "FOCUSED",
        createdAt: created,
        updatedAt: created,
      })
  );

  // 4. Setup Cost (with optional receiptLocalPath omitted)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("setup_costs")
      .doc("cost_1")
      .set({
        userId: ALICE_UID,
        title: "DSC & LLP Name Reservation",
        amountInr: 4500,
        bucket: "LICENCES",
        paymentMode: "UPI",
        dateKey: "2026-12-03",
        notes: "MCA Challan #991",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject future timestamp & invalid negative cost & unexpected @DocumentId field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("setup_costs")
      .doc("cost_bad_future")
      .set({
        userId: ALICE_UID,
        title: "Future Entry",
        amountInr: 500,
        bucket: "OTHER",
        paymentMode: "CASH",
        dateKey: "2026-12-03",
        notes: "",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("setup_costs")
      .doc("cost_bad_id")
      .set({
        id: "cost_bad_id",
        userId: ALICE_UID,
        title: "Bad Id Field",
        amountInr: 500,
        bucket: "OTHER",
        paymentMode: "CASH",
        dateKey: "2026-12-03",
        notes: "",
        createdAt: created,
        updatedAt: created,
      })
  );
});

test("Cross-user isolation: Bob cannot read or modify Alice's data and unverified admin email is rejected", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_1")
      .set({
        userId: ALICE_UID,
        title: "Udyam MSME",
        authority: "MSME Portal",
        status: "PENDING",
        estimatedCostInr: 0,
        dueDateKey: "",
        notes: "",
        createdAt: created,
        updatedAt: created,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("stages").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_1")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_1")
      .update({
        status: "COMPLETED",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Email spoofing test: matching admin email with email_verified = false must fail
  const spoofedAdminDb = testEnv
    .authenticatedContext(BOB_UID, {
      email: "smartbunny127@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(
    spoofedAdminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_1")
      .update({
        status: "COMPLETED",
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});
