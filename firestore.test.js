const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const OWNER_UID = "owner_uid_003";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("publicProfiles").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("teamApplications").get());
});

test("Private user PII account is isolated to owner and admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      accountType: "professional",
      country: "United Kingdom",
      preferredLanguage: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or mutate Alice's PII record
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ country: "Other", updatedAt: now }));

  // Alice cannot self-promote to vn_team
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ accountType: "vn_team", updatedAt: now })
  );
});

test("Public profile prevents self-verification", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Creator",
      username: "alice_vn",
      headline: "Creative Director",
      bio: "Building global brand campaigns.",
      category: "Creative Advertising",
      specialization: "Creative Director",
      skills: ["Direction", "Branding"],
      country: "UAE",
      availability: "available",
      verificationLevel: "vn_owner", // forbidden self-verification
      portfolioCount: 0,
      followersCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Creator",
      username: "alice_vn",
      headline: "Creative Director",
      bio: "Building global brand campaigns.",
      category: "Creative Advertising",
      specialization: "Creative Director",
      skills: ["Direction", "Branding"],
      country: "UAE",
      availability: "available",
      verificationLevel: "none",
      portfolioCount: 0,
      followersCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      verificationLevel: "professional",
      updatedAt: now,
    })
  );
});

test("Team recruitment workflow restricts approval to verified owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedOwner = testEnv
    .authenticatedContext("spoof_uid", { email: "njma6797@gmail.com", email_verified: false })
    .firestore();
  const verifiedOwner = testEnv
    .authenticatedContext(OWNER_UID, { email: "njma6797@gmail.com", email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("teamApplications").doc("app_1").set({
      applicantId: ALICE_UID,
      applicantName: "Alice Creator",
      specialization: "Art Director",
      experienceYears: 6,
      skills: ["Art Direction", "Campaigns"],
      portfolioUrl: "https://vndigital.duckdns.org/u/alice_vn",
      message: "Excited to contribute to international VN Digital campaigns.",
      status: "submitted",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Applicant cannot self-approve
  await assertFails(
    aliceDb.collection("teamApplications").doc("app_1").update({
      status: "approved",
      updatedAt: now,
    })
  );

  // Unverified spoofed owner email must be denied
  await assertFails(
    spoofedOwner.collection("teamApplications").doc("app_1").update({
      status: "approved",
      updatedAt: now,
    })
  );

  // Verified official owner succeeds
  await assertSucceeds(
    verifiedOwner.collection("teamApplications").doc("app_1").update({
      status: "approved",
      reviewNote: "Strong portfolio review.",
      updatedAt: now,
    })
  );
});

test("Portfolio queries enforce visibility alignment and reject future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const future = new Date(Date.now() + 60000);

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("portfolioProjects").doc("proj_future").set({
      ownerId: ALICE_UID,
      ownerName: "Alice",
      slug: "future-case",
      title: "Future Case",
      category: "Design",
      description: "Test description",
      clientType: "Tech",
      tools: ["Figma"],
      skills: ["UI/UX"],
      imageKey: "digital",
      visibility: "public",
      featured: false,
      createdAt: future,
      updatedAt: future,
    })
  );

  await assertSucceeds(
    aliceDb.collection("portfolioProjects").doc("proj_pub").set({
      ownerId: ALICE_UID,
      ownerName: "Alice",
      slug: "obsidian-brand",
      title: "Obsidian Brand System",
      category: "Design",
      description: "Complete visual identity system.",
      clientType: "Luxury Retail",
      tools: ["Illustrator", "Figma"],
      skills: ["Brand Identity"],
      imageKey: "branding",
      visibility: "public",
      featured: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Aligned public query succeeds
  await assertSucceeds(
    bobDb.collection("portfolioProjects").where("visibility", "==", "public").get()
  );

  // Unfiltered query must fail
  await assertFails(bobDb.collection("portfolioProjects").get());
});

test("Conversations isolate access to memberUids", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const outsider = testEnv.authenticatedContext("eve_uid").firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      peerTitle: "Creative Brief",
      lastMessage: "Hello Bob!",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("conversations").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(outsider.collection("conversations").doc("conv_1").get());
});
