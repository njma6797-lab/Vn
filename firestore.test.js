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

  // Members can send messages in their own conversation
  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").collection("messages").doc("msg_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderName: "Alice",
      text: "Welcome to VN Digital!",
      createdAt: now,
    })
  );

  // Outsider cannot inject messages into Alice & Bob's conversation even by listing themselves in memberUids
  await assertFails(
    outsider.collection("conversations").doc("conv_1").collection("messages").doc("evil_msg").set({
      memberUids: ["eve_uid", ALICE_UID],
      senderId: "eve_uid",
      senderName: "Eve",
      text: "Injected message",
      createdAt: now,
    })
  );

  // Outsider cannot read messages from Alice & Bob's conversation
  await assertFails(
    outsider.collection("conversations").doc("conv_1").collection("messages").doc("msg_1").get()
  );

  // Self-conversation must be denied
  await assertFails(
    aliceDb.collection("conversations").doc("self_conv").set({
      memberUids: [ALICE_UID, ALICE_UID],
      peerTitle: "Self",
      lastMessage: "Hi",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User account create rejects spoofed email and profile update allows safe edits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Cannot register someone else's email (e.g., owner email)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "njma6797@gmail.com",
      accountType: "professional",
      country: "UAE",
      preferredLanguage: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Matching email succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      accountType: "professional",
      country: "UAE",
      preferredLanguage: "en",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Creator",
      username: "alice_vn",
      headline: "",
      bio: "",
      category: "Creative Advertising",
      specialization: "Creative Director",
      skills: [],
      country: "UAE",
      availability: "available",
      verificationLevel: "none",
      portfolioCount: 0,
      followersCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Safe profile edit without touching verificationLevel succeeds
  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      headline: "Senior Art Director",
      bio: "Leading campaigns across London and Dubai.",
      skills: ["Art Direction", "Film"],
      updatedAt: now,
    })
  );
});

test("Posts prevent verification spoofing, counter inflation, and orphaned comments", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Spoofed authorVerification denied
  await assertFails(
    aliceDb.collection("posts").doc("post_spoof").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorUsername: "alice_vn",
      authorHeadline: "Director",
      authorVerification: "vn_owner",
      category: "Creative Advertising",
      postType: "update",
      title: "Fake Owner Post",
      body: "Spoofing badge.",
      likesCount: 0,
      commentsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid post creation succeeds
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorUsername: "alice_vn",
      authorHeadline: "Director",
      authorVerification: "none",
      category: "Creative Advertising",
      postType: "update",
      title: "Campaign Launch",
      body: "Shipping our new visual identity system.",
      likesCount: 0,
      commentsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // +1 like succeeds
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: now,
    })
  );

  // Inflating likesCount by +100 denied
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      likesCount: 101,
      updatedAt: now,
    })
  );

  // Comment on existing post succeeds
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      authorId: BOB_UID,
      authorName: "Bob",
      text: "Clean typography!",
      createdAt: now,
    })
  );

  // Comment on non-existent post denied
  await assertFails(
    bobDb.collection("posts").doc("missing_post").collection("comments").doc("c_bad").set({
      authorId: BOB_UID,
      authorName: "Bob",
      text: "Orphan comment",
      createdAt: now,
    })
  );
});

test("Job applications enforce real job existence and matching posterId", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("jobs").doc("job_1").set({
      posterId: ALICE_UID,
      companyName: "VN Studio",
      title: "Motion Designer",
      specialization: "Motion Designer",
      description: "Design 3D motion spots for global brand launches.",
      requiredSkills: ["After Effects", "Blender"],
      country: "UAE",
      workMode: "remote",
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Spoofed posterId rejected
  await assertFails(
    bobDb.collection("jobApplications").doc("ja_spoof").set({
      jobId: "job_1",
      jobTitle: "Motion Designer",
      applicantId: BOB_UID,
      applicantName: "Bob",
      posterId: "wrong_poster_uid",
      coverMessage: "I would love to join the motion team.",
      status: "submitted",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid application matching posterId succeeds
  await assertSucceeds(
    bobDb.collection("jobApplications").doc("ja_ok").set({
      jobId: "job_1",
      jobTitle: "Motion Designer",
      applicantId: BOB_UID,
      applicantName: "Bob",
      posterId: ALICE_UID,
      coverMessage: "I would love to join the motion team.",
      status: "submitted",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Profile supports avatar/banner/CV while keeping vn_admin strictly owner-assigned", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const verifiedOwner = testEnv
    .authenticatedContext(OWNER_UID, { email: "njma6797@gmail.com", email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Creator",
      username: "alice_vn",
      headline: "Motion Designer",
      bio: "Designing campaigns worldwide.",
      category: "Design",
      specialization: "Motion Designer",
      skills: ["Motion"],
      country: "Egypt",
      availability: "available",
      verificationLevel: "none",
      portfolioCount: 0,
      followersCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid base64 image Data URLs and CV summary succeed
  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      avatarDataUrl: "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD/",
      bannerDataUrl: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJ",
      cvSummary: "8+ years leading creative campaigns across Cairo and Dubai.",
      updatedAt: now,
    })
  );

  // Invalid javascript:/http: URL rejected
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      avatarDataUrl: "javascript:alert(1)",
      updatedAt: now,
    })
  );

  // Regular user cannot self-assign vn_admin
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).update({
      verificationLevel: "vn_admin",
      updatedAt: now,
    })
  );

  // Verified owner can assign vn_admin (Moderator) and vn_team (Worker)
  await assertSucceeds(
    verifiedOwner.collection("publicProfiles").doc(ALICE_UID).update({
      verificationLevel: "vn_admin",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    verifiedOwner.collection("publicProfiles").doc(ALICE_UID).update({
      verificationLevel: "vn_team",
      updatedAt: now,
    })
  );
});
