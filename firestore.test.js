const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_host_01";
const BOB_UID = "bob_viewer_02";
const ADMIN_UID = "admin_super_00";
const ADMIN_EMAIL = "ijaz2094@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    starId: "LS-" + uid.slice(0, 6).toUpperCase(),
    displayName: "Star Creator",
    bio: "Live Star creator",
    avatarUrl: "",
    online: true,
    accountStatus: "ACTIVE",
    role: "USER",
    coins: 250,
    diamonds: 0,
    followersCount: 0,
    followingCount: 0,
    totalGiftsSent: 0,
    totalGiftsReceived: 0,
    preferredLanguage: "en",
    darkModeEnabled: true,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").where("accountStatus", "==", "ACTIVE").get());
  await assertFails(unauthDb.collection("live_rooms").where("status", "==", "LIVE").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
});

test("User profile create, PII isolation, and role-escalation guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Valid create mirrors UserSocialRepository.ensureUserProfile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("info").set({
      userId: ALICE_UID,
      email: "alice@example.com",
      payoutMethod: "Bank Transfer",
      payoutAccount: "",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read Alice's private PII doc
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("private").doc("info").get());

  // Alice cannot self-escalate role to ADMIN or include extra ghost fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid filtered user directory query succeeds; unfiltered query fails
  await assertSucceeds(aliceDb.collection("users").where("accountStatus", "==", "ACTIVE").get());
  await assertFails(aliceDb.collection("users").get());
});

test("Live room lifecycle, seats, chat, and gift rules match Kotlin repository", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID)));

  // Host creates live room
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("room_1").set({
      hostId: ALICE_UID,
      hostName: "Alice Star",
      hostStarId: "LS-ALICE1",
      hostAvatarUrl: "",
      title: "Midnight Acoustic Live",
      category: "Music",
      coverKey: "music",
      status: "LIVE",
      viewerCount: 1,
      totalDiamondsEarned: 0,
      maxGuestSeats: 4,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  // Host creates seat_0
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("room_1").collection("seats").doc("seat_0").set({
      roomId: "room_1",
      seatIndex: 0,
      guestId: "",
      guestName: "",
      guestAvatarUrl: "",
      seatStatus: "OPEN",
      micMuted: false,
      updatedAt: now,
    })
  );

  // Bob joins seat_0
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("room_1").collection("seats").doc("seat_0").update({
      guestId: BOB_UID,
      guestName: "Bob",
      guestAvatarUrl: "",
      seatStatus: "OCCUPIED",
      micMuted: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob sends chat message
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("room_1").collection("messages").doc("msg_1").set({
      roomId: "room_1",
      senderId: BOB_UID,
      senderName: "Bob",
      senderStarId: "LS-BOB002",
      text: "Hello Live Star!",
      messageType: "CHAT",
      giftCoins: 0,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot spoof Alice as message sender
  await assertFails(
    bobDb.collection("live_rooms").doc("room_1").collection("messages").doc("msg_2").set({
      roomId: "room_1",
      senderId: ALICE_UID,
      senderName: "Spoof",
      senderStarId: "LS-BOB002",
      text: "Spoofed!",
      messageType: "CHAT",
      giftCoins: 0,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Discovery query matches Kotlin
  await assertSucceeds(bobDb.collection("live_rooms").where("status", "==", "LIVE").get());
  await assertFails(bobDb.collection("live_rooms").get());
});

test("Withdrawals, gifts catalog, and admin role protections", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  // Non-admin and unverified-email spoof cannot create gifts
  await assertFails(
    bobDb.collection("gifts").doc("gift_1").set({
      name: "Fake Gift",
      category: "Classic",
      coinPrice: 10,
      diamondValue: 8,
      iconKey: "rose",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    spoofAdminDb.collection("gifts").doc("gift_1").set({
      name: "Spoof Gift",
      category: "Classic",
      coinPrice: 10,
      diamondValue: 8,
      iconKey: "rose",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified Admin creates gift & approves withdrawal
  await assertSucceeds(
    realAdminDb.collection("gifts").doc("gift_1").set({
      name: "Star Rose",
      category: "Classic",
      coinPrice: 10,
      diamondValue: 8,
      iconKey: "rose",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("withdrawals").doc("wd_1").set({
      userId: BOB_UID,
      userName: "Bob Host",
      diamondsAmount: 500,
      payoutUsd: 5.0,
      payoutMethod: "PayPal",
      payoutAccount: "bob@example.com",
      status: "PENDING",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot self-approve his withdrawal
  await assertFails(
    bobDb.collection("withdrawals").doc("wd_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can approve withdrawal
  await assertSucceeds(
    realAdminDb.collection("withdrawals").doc("wd_1").update({
      status: "APPROVED",
      adminNote: "Paid via PayPal",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Scoped withdrawal list query succeeds; unscoped fails for Bob
  await assertSucceeds(bobDb.collection("withdrawals").where("userId", "==", BOB_UID).get());
  await assertFails(bobDb.collection("withdrawals").get());
});

test("Audio party rooms support up to 100 guest seats with custom crownSeatCount and PARTY_VOICE/PARTY_VIDEO modes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("party_100").set({
      hostId: ALICE_UID,
      hostName: "Alice Host",
      hostStarId: "LS-ALICE1",
      hostAvatarUrl: "",
      title: "100-Seat Crown Audio Room",
      category: "Chatting",
      coverKey: "party",
      roomType: "PARTY_VOICE",
      status: "LIVE",
      viewerCount: 1,
      totalDiamondsEarned: 0,
      maxGuestSeats: 100,
      crownSeatCount: 6,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("party_100").collection("seats").doc("seat_99").set({
      roomId: "party_100",
      seatIndex: 99,
      guestId: "",
      guestName: "",
      guestAvatarUrl: "",
      seatStatus: "OPEN",
      micMuted: false,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("live_rooms").doc("party_101").set({
      hostId: ALICE_UID,
      hostName: "Alice Host",
      hostStarId: "LS-ALICE1",
      hostAvatarUrl: "",
      title: "Too Many Seats",
      category: "Chatting",
      coverKey: "party",
      roomType: "PARTY_VOICE",
      status: "LIVE",
      viewerCount: 1,
      totalDiamondsEarned: 0,
      maxGuestSeats: 101,
      crownSeatCount: 6,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );
});

test("Host can start/end VIDEO and AUDIO PK battles and non-hosts cannot hijack pkActive", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("pk_video_room").set({
      hostId: ALICE_UID,
      hostName: "Alice Host",
      hostStarId: "LS-ALICE1",
      hostAvatarUrl: "",
      title: "Dance Live",
      category: "Dancing",
      coverKey: "stage",
      roomType: "LIVE",
      status: "LIVE",
      viewerCount: 5,
      totalDiamondsEarned: 0,
      maxGuestSeats: 4,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  // Host starts VIDEO PK
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("pk_video_room").update({
      pkActive: true,
      pkMode: "VIDEO",
      pkOpponentId: BOB_UID,
      pkOpponentName: "Bob Challenger",
      pkOpponentAvatarUrl: "",
      pkOpponentRoomId: "room_bob",
      pkLabel: "Punishment PK",
      pkLeftScore: 0,
      pkRightScore: 0,
      pkEndsAtMillis: Date.now() + 180000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Viewer can update PK score via gift
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("pk_video_room").update({
      totalDiamondsEarned: 10,
      pkLeftScore: 100,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Non-host cannot hijack pkActive or change opponent
  await assertFails(
    bobDb.collection("live_rooms").doc("pk_video_room").update({
      pkActive: false,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Direct inbox conversations and messages enforce participant isolation and sender integrity", async () => {
  const CHARLIE_UID = "charlie_outsider_03";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const convId = `${ALICE_UID}_${BOB_UID}`;

  // Alice creates conversation and sends first DM to Bob
  await assertSucceeds(
    aliceDb.collection("direct_conversations").doc(convId).set({
      participantIds: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      participantAvatars: { [ALICE_UID]: "", [BOB_UID]: "" },
      lastMessage: "Hey Bob!",
      lastSenderId: ALICE_UID,
      unreadByUser: { [ALICE_UID]: 0, [BOB_UID]: 1 },
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("direct_conversations").doc(convId).collection("messages").doc("dm_1").set({
      conversationId: convId,
      participantIds: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderName: "Alice",
      recipientId: BOB_UID,
      text: "Hey Bob!",
      messageType: "TEXT",
      createdAt: now,
    })
  );

  // Bob can query his conversations & messages and reply
  await assertSucceeds(bobDb.collection("direct_conversations").where("participantIds", "array-contains", BOB_UID).get());
  await assertSucceeds(bobDb.collection("direct_conversations").doc(convId).collection("messages").where("participantIds", "array-contains", BOB_UID).get());

  // Outsider Charlie cannot read conversation, query messages, or inject a message
  await assertFails(charlieDb.collection("direct_conversations").doc(convId).get());
  await assertFails(charlieDb.collection("direct_conversations").doc(convId).collection("messages").doc("dm_1").get());
  await assertFails(
    charlieDb.collection("direct_conversations").doc(convId).collection("messages").doc("dm_hack").set({
      conversationId: convId,
      participantIds: [ALICE_UID, BOB_UID],
      senderId: CHARLIE_UID,
      senderName: "Charlie",
      recipientId: BOB_UID,
      text: "Intruder!",
      messageType: "TEXT",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin can generate/edit hosts and publish/edit unlimited live stream posts while non-admins cannot", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);
  const generatedHostId = "generated_host_99";

  // Non-admin cannot create a profile for another host UID
  await assertFails(
    bobDb.collection("users").doc(generatedHostId).set({
      ...validUserPayload(generatedHostId),
      role: "HOST",
    })
  );

  // Admin creates and edits a generated host
  await assertSucceeds(
    realAdminDb.collection("users").doc(generatedHostId).set({
      ...validUserPayload(generatedHostId),
      displayName: "Zoya Star",
      starId: "LS-ZOYA99",
      role: "HOST",
      coins: 5000,
      diamonds: 12000,
    })
  );

  await assertSucceeds(
    realAdminDb.collection("users").doc(generatedHostId).update({
      displayName: "Zoya Official",
      starId: "LS-ZOYA01",
      bio: "Featured Live Singer",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Non-admin cannot publish a live room under someone else's hostId
  await assertFails(
    bobDb.collection("live_rooms").doc("post_spoof").set({
      hostId: generatedHostId,
      hostName: "Zoya Official",
      hostStarId: "LS-ZOYA01",
      hostAvatarUrl: "",
      title: "Spoofed Stream",
      category: "Music",
      coverKey: "stage",
      roomType: "LIVE",
      status: "LIVE",
      viewerCount: 50,
      totalDiamondsEarned: 0,
      maxGuestSeats: 6,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  // Admin publishes and edits a live stream post for the generated host
  await assertSucceeds(
    realAdminDb.collection("live_rooms").doc("admin_post_1").set({
      hostId: generatedHostId,
      hostName: "Zoya Official",
      hostStarId: "LS-ZOYA01",
      hostAvatarUrl: "avatar_2",
      title: "Evening Acoustic Gala",
      category: "Singing",
      coverKey: "singer",
      roomType: "LIVE",
      status: "LIVE",
      viewerCount: 150,
      totalDiamondsEarned: 0,
      maxGuestSeats: 6,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    realAdminDb.collection("live_rooms").doc("admin_post_1").update({
      title: "Updated Acoustic Show",
      viewerCount: 320,
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Multi-user live audio calls allow multiple callers while restricting attend/on/cut to host", async () => {
  const CHARLIE_UID = "charlie_caller_03";
  const DAVE_UID = "dave_caller_04";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const daveDb = testEnv.authenticatedContext(DAVE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("call_room_1").set({
      hostId: ALICE_UID,
      hostName: "Alice Host",
      hostStarId: "LS-ALICE1",
      hostAvatarUrl: "",
      title: "Live Call Show",
      category: "Chatting",
      coverKey: "stage",
      roomType: "LIVE",
      status: "LIVE",
      viewerCount: 10,
      totalDiamondsEarned: 0,
      maxGuestSeats: 4,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  // Multiple users (Bob, Charlie, Dave) call the host simultaneously
  for (const [uid, db, name] of [
    [BOB_UID, bobDb, "Bob"],
    [CHARLIE_UID, charlieDb, "Charlie"],
    [DAVE_UID, daveDb, "Dave"],
  ]) {
    await assertSucceeds(
      db.collection("live_rooms").doc("call_room_1").collection("audio_calls").doc(uid).set({
        roomId: "call_room_1",
        callerId: uid,
        callerName: name,
        callerStarId: "LS-CALL",
        callerAvatarUrl: "",
        callStatus: "RINGING",
        micMuted: false,
        hostEnabled: false,
        requestedAt: now,
        updatedAt: now,
      })
    );
  }

  // Caller cannot self-promote to ON_AIR without host attending
  await assertFails(
    bobDb.collection("live_rooms").doc("call_room_1").collection("audio_calls").doc(BOB_UID).update({
      callStatus: "ON_AIR",
      hostEnabled: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Host attends Bob & Charlie, puts Bob on HOLD, turns Bob back ON_AIR, and cuts Dave
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("call_room_1").collection("audio_calls").doc(BOB_UID).update({
      callStatus: "ON_AIR",
      hostEnabled: true,
      micMuted: false,
      updatedAt: new Date(Date.now() - 450),
    })
  );
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("call_room_1").collection("audio_calls").doc(CHARLIE_UID).update({
      callStatus: "ON_AIR",
      hostEnabled: true,
      micMuted: false,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("call_room_1").collection("audio_calls").doc(BOB_UID).update({
      callStatus: "HOLD",
      hostEnabled: false,
      updatedAt: new Date(Date.now() - 350),
    })
  );
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("call_room_1").collection("audio_calls").doc(BOB_UID).update({
      callStatus: "ON_AIR",
      hostEnabled: true,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("call_room_1").collection("audio_calls").doc(DAVE_UID).update({
      callStatus: "ENDED",
      hostEnabled: false,
      updatedAt: new Date(Date.now() - 250),
    })
  );

  // Dave can re-call after being cut, and Bob can mute himself while ON_AIR
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("call_room_1").collection("audio_calls").doc(BOB_UID).update({
      micMuted: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    daveDb.collection("live_rooms").doc("call_room_1").collection("audio_calls").doc(DAVE_UID).set({
      roomId: "call_room_1",
      callerId: DAVE_UID,
      callerName: "Dave",
      callerStarId: "LS-CALL",
      callerAvatarUrl: "",
      callStatus: "RINGING",
      micMuted: false,
      hostEnabled: false,
      requestedAt: new Date(Date.now() - 150),
      updatedAt: new Date(Date.now() - 150),
    })
  );
});

test("Verified payout accounts (JazzCash, EasyPaisa, Bank Account) enforce owner isolation and verification invariants", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice saves phone-verified JazzCash payout details
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("info").set({
      userId: ALICE_UID,
      email: "alice@example.com",
      payoutMethod: "JazzCash",
      payoutAccount: "03001234567",
      payoutAccountTitle: "Alice Raza",
      bankName: "",
      verifiedPhoneNumber: "+923001234567",
      payoutVerified: true,
      payoutVerifiedAt: now,
      updatedAt: now,
    })
  );

  // Alice updates to Bank Account with bankName
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("info").set({
      userId: ALICE_UID,
      payoutMethod: "Bank Account",
      payoutAccount: "PK36MEZN0002810101234567",
      payoutAccountTitle: "Alice Raza",
      bankName: "Meezan Bank",
      verifiedPhoneNumber: "+923001234567",
      payoutVerified: true,
      payoutVerifiedAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Payout account can be saved directly without phone OTP verification
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("info").set({
      userId: ALICE_UID,
      payoutMethod: "EasyPaisa",
      payoutAccount: "03451234567",
      payoutAccountTitle: "Alice Raza",
      bankName: "",
      verifiedPhoneNumber: "",
      payoutVerified: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Cannot mark payoutVerified=true without payoutAccount
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("info").set({
      userId: ALICE_UID,
      payoutMethod: "EasyPaisa",
      payoutAccount: "",
      payoutAccountTitle: "Alice Raza",
      bankName: "",
      payoutVerified: true,
      updatedAt: new Date(Date.now() - 350),
    })
  );

  // Bob cannot read or overwrite Alice's verified payout account
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("private").doc("info").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("info").set({
      userId: ALICE_UID,
      payoutMethod: "JazzCash",
      payoutAccount: "03119999999",
      payoutAccountTitle: "Hijack",
      bankName: "",
      verifiedPhoneNumber: "+923119999999",
      payoutVerified: true,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Host verification saves gender/username/original photo/face flag while blocking userLevel self-escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID)));

  // Woman saves verification details (username, FEMALE, faceVerified, originalLivePhotoUrl, hostPhoneVerified, hostVerified)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "alice_queen",
      gender: "FEMALE",
      originalLivePhotoUrl: "content://media/picker/alice_original.jpg",
      hostCityCountry: "Lahore, Pakistan",
      faceVerified: true,
      hostPhoneVerified: true,
      hostVerified: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Man can complete verification details but CANNOT self-escalate his userLevel to 5
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      username: "bob_singer",
      gender: "MALE",
      originalLivePhotoUrl: "content://media/picker/bob_original.jpg",
      hostCityCountry: "Karachi, Pakistan",
      faceVerified: true,
      hostPhoneVerified: true,
      hostVerified: true,
      updatedAt: new Date(Date.now() - 350),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      userLevel: 5,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Admin can promote Man to Level 5
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      userLevel: 5,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("User profile supports up to 6 galleryPhotos and Admin can edit/delete packages and banners", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Owner can save up to 6 gallery photos
  const sixPhotos = [
    "file:///data/user/0/app/files/profile_photos/p1.jpg",
    "file:///data/user/0/app/files/profile_photos/p2.jpg",
    "file:///data/user/0/app/files/profile_photos/p3.jpg",
    "file:///data/user/0/app/files/profile_photos/p4.jpg",
    "file:///data/user/0/app/files/profile_photos/p5.jpg",
    "file:///data/user/0/app/files/profile_photos/p6.jpg",
  ];
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      galleryPhotos: sixPhotos,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Saving 7 gallery photos fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      galleryPhotos: [...sixPhotos, "file:///extra.jpg"],
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Non-admin cannot create/edit packages or banners
  await assertFails(
    bobDb.collection("recharge_packages").doc("pkg_1").set({
      title: "Fake Pack",
      coins: 10000,
      bonusCoins: 0,
      priceUsd: 0.99,
      badge: "Fake",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("banners").doc("ban_1").set({
      title: "Fake Banner",
      subtitle: "Fake subtitle",
      actionRoute: "discover",
      imageKey: "stage",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can create, edit, and delete packages and banners
  await assertSucceeds(
    adminDb.collection("recharge_packages").doc("pkg_1").set({
      title: "10K Coin Pack",
      coins: 10000,
      bonusCoins: 500,
      priceUsd: 0.99,
      badge: "₹300 • Popular",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("recharge_packages").doc("pkg_1").update({
      title: "15K Coin Pack",
      coins: 15000,
      bonusCoins: 1500,
      priceUsd: 1.485,
      badge: "₹450 • Edited",
      active: true,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(adminDb.collection("recharge_packages").doc("pkg_1").delete());

  await assertSucceeds(
    adminDb.collection("banners").doc("ban_1").set({
      title: "Mega Coin Event",
      subtitle: "Top up 10,000 coins for ₹300 today!",
      actionRoute: "wallet",
      imageKey: "stage",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("banners").doc("ban_1").update({
      title: "Updated Event Banner",
      subtitle: "Edited banner text running live now",
      actionRoute: "discover",
      imageKey: "party",
      active: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(adminDb.collection("banners").doc("ban_1").delete());
});

test("Admin Nash deposit wallets and user JazzCash/EasyPaisa/Bank deposit requests enforce zero-trust rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  // Non-admin cannot modify Nash deposit wallet numbers in platform_settings
  await assertFails(
    bobDb.collection("platform_settings").doc("config").set({
      defaultAgencyCommissionPercent: 10,
      platformFeePercent: 20,
      minWithdrawalDiamonds: 100000,
      maxWithdrawalDiamonds: 100000,
      usdToInrRate: 270,
      withdrawalFeeUsd: 1.0,
      paymentGatewayLabel: "JazzCash • EasyPaisa • Bank",
      paymentGatewayEnabled: true,
      maintenanceMode: false,
      welcomeCoins: 250,
      depositHolderName: "Nash",
      depositJazzCashNumber: "03009999999",
      depositEasyPaisaNumber: "03459999999",
      depositBankAccountNumber: "PK36MEZN0002810101999999",
      depositBankName: "Meezan Bank",
      updatedAt: now,
    })
  );

  // Admin saves Nash deposit wallet numbers including Binance USDT
  await assertSucceeds(
    adminDb.collection("platform_settings").doc("config").set({
      defaultAgencyCommissionPercent: 10,
      platformFeePercent: 20,
      minWithdrawalDiamonds: 100000,
      maxWithdrawalDiamonds: 100000,
      usdToInrRate: 270,
      withdrawalFeeUsd: 1.0,
      paymentGatewayLabel: "JazzCash • EasyPaisa • Bank • Binance USDT",
      paymentGatewayEnabled: true,
      maintenanceMode: false,
      welcomeCoins: 250,
      depositHolderName: "Nash",
      depositJazzCashNumber: "03001112233",
      depositEasyPaisaNumber: "03451112233",
      depositBankAccountNumber: "PK36MEZN0002810101234567",
      depositBankName: "Meezan Bank",
      depositBinanceUsdtAddress: "TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE",
      depositBinanceUsdtNetwork: "TRC20",
      updatedAt: now,
    })
  );

  // User submits a PENDING JazzCash deposit with CID, phone number & screenshot
  const depositPayload = {
    userId: ALICE_UID,
    userName: "Alice Star",
    userStarId: "LS-ALICE1",
    packageId: "coin_300_starter",
    packageTitle: "Starter Coin Pack",
    coins: 10000,
    bonusCoins: 0,
    priceUsd: 0.99,
    amountInr: 300,
    paymentMethod: "JazzCash",
    receiverName: "Nash",
    receiverAccount: "03001112233",
    cidNumber: "TID-987654321",
    senderPhone: "03005556677",
    screenshotUrl: "file:///data/user/0/app/files/deposits/dep_1.jpg",
    status: "PENDING",
    adminNote: "",
    createdAt: now,
    updatedAt: now,
  };
  await assertSucceeds(aliceDb.collection("deposits").doc("dep_1").set(depositPayload));

  // User submits a PENDING Binance USDT deposit with TxID, Binance Pay ID & screenshot
  await assertSucceeds(
    aliceDb.collection("deposits").doc("dep_binance_1").set({
      ...depositPayload,
      paymentMethod: "Binance USDT",
      receiverAccount: "TRC20: TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE",
      cidNumber: "BINANCE-TXID-88442211",
      senderPhone: "PayID-445566",
    })
  );

  // User saves Binance USDT payout account and submits a Binance USDT withdrawal request
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("info").set({
      userId: ALICE_UID,
      payoutMethod: "Binance USDT",
      payoutAccount: "TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE",
      payoutAccountTitle: "Alice Raza",
      bankName: "TRC20",
      verifiedPhoneNumber: "",
      payoutVerified: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("withdrawals").doc("wd_binance_1").set({
      userId: ALICE_UID,
      userName: "Alice Star",
      diamondsAmount: 100000,
      payoutUsd: 9.0,
      payoutMethod: "Binance USDT (TRC20)",
      payoutAccount: "TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE • Alice Raza",
      status: "PENDING",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // User cannot create an already APPROVED deposit
  await assertFails(
    aliceDb.collection("deposits").doc("dep_spoof").set({
      ...depositPayload,
      status: "APPROVED",
    })
  );

  // User cannot self-approve their PENDING deposit
  await assertFails(
    aliceDb.collection("deposits").doc("dep_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read and unfiltered list fail; owner filtered query succeeds
  await assertFails(bobDb.collection("deposits").doc("dep_1").get());
  await assertFails(aliceDb.collection("deposits").get());
  await assertSucceeds(aliceDb.collection("deposits").where("userId", "==", ALICE_UID).get());

  // Admin can list all deposits and approve Alice's deposit
  await assertSucceeds(adminDb.collection("deposits").get());
  await assertSucceeds(
    adminDb.collection("deposits").doc("dep_1").update({
      status: "APPROVED",
      adminNote: "Verified TID & screenshot by Nash",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    adminDb.collection("deposits").doc("dep_binance_1").update({
      status: "APPROVED",
      adminNote: "Verified Binance USDT TxID by Nash",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Password-locked Live & Audio rooms enforce password setup, 2-user private limit, and prevent viewer lock hijacking", async () => {
  const CHARLIE_UID = "charlie_third_03";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  // Host creates password-locked 2-user private Audio Party room
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("locked_audio_1").set({
      hostId: ALICE_UID,
      hostName: "Alice Star",
      hostStarId: "LS-ALICE1",
      hostAvatarUrl: "",
      title: "Private Duo Audio",
      category: "Chatting",
      coverKey: "party",
      roomType: "PARTY_VOICE",
      status: "LIVE",
      viewerCount: 1,
      totalDiamondsEarned: 0,
      maxGuestSeats: 8,
      crownSeatCount: 4,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      roomLocked: true,
      roomPassword: "7788",
      privateTwoUserOnly: true,
      unlockedUserIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  // Host can also lock a Video Live room
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("locked_live_1").set({
      hostId: ALICE_UID,
      hostName: "Alice Star",
      hostStarId: "LS-ALICE1",
      hostAvatarUrl: "",
      title: "Private Video Live",
      category: "Music",
      coverKey: "stage",
      roomType: "LIVE",
      status: "LIVE",
      viewerCount: 1,
      totalDiamondsEarned: 0,
      maxGuestSeats: 4,
      crownSeatCount: 2,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      roomLocked: true,
      roomPassword: "pass99",
      privateTwoUserOnly: false,
      unlockedUserIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  // Locking a room with empty password fails validation
  await assertFails(
    aliceDb.collection("live_rooms").doc("locked_bad").set({
      hostId: ALICE_UID,
      hostName: "Alice Star",
      hostStarId: "LS-ALICE1",
      hostAvatarUrl: "",
      title: "No Pass",
      category: "Music",
      coverKey: "stage",
      roomType: "LIVE",
      status: "LIVE",
      viewerCount: 1,
      totalDiamondsEarned: 0,
      maxGuestSeats: 4,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      roomLocked: true,
      roomPassword: "",
      privateTwoUserOnly: true,
      unlockedUserIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  // First user (Bob) unlocks the 2-user private room
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("locked_audio_1").update({
      unlockedUserIds: [BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Second non-host user (Charlie) is blocked because privateTwoUserOnly = true already has 1 unlocked user (Host + Bob = 2)
  await assertFails(
    charlieDb.collection("live_rooms").doc("locked_audio_1").update({
      unlockedUserIds: [BOB_UID, CHARLIE_UID],
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Non-host Bob cannot change roomPassword or unlock room
  await assertFails(
    bobDb.collection("live_rooms").doc("locked_audio_1").update({
      roomLocked: false,
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Host can update password or unlock the room
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("locked_audio_1").update({
      roomLocked: false,
      roomPassword: "",
      privateTwoUserOnly: false,
      unlockedUserIds: [],
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Host hourly rewards, coin games, admin reward config, and $25 1-2 month referrals enforce zero-trust rules", async () => {
  const CHARLIE_UID = "charlie_outsider_03";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID)));

  // Admin saves reward (2000 Live / 1000 Party), reward banner, and $25 referral settings
  await assertSucceeds(
    adminDb.collection("platform_settings").doc("config").set({
      defaultAgencyCommissionPercent: 10,
      platformFeePercent: 20,
      minWithdrawalDiamonds: 100000,
      maxWithdrawalDiamonds: 100000,
      usdToInrRate: 270,
      withdrawalFeeUsd: 1.0,
      paymentGatewayLabel: "JazzCash • EasyPaisa • Bank • Binance USDT",
      paymentGatewayEnabled: true,
      maintenanceMode: false,
      welcomeCoins: 250,
      liveHourlyRewardCoins: 2000,
      partyHourlyRewardCoins: 1000,
      pkMissionRewardCoins: 500,
      rewardRequiredMinutes: 60,
      rewardsEnabled: true,
      rewardBannerTitle: "لائیو ٹاسک لیول کی تفصیلات",
      rewardBannerSubtitle: "تفصیلات کے لیے یہاں کلک کریں۔",
      referralBonusUsd: 25.0,
      referralRequiredMonths: 1,
      referralMinLiveHoursPerMonth: 30,
      updatedAt: now,
    })
  );

  // Alice records 60 live minutes & claims 2,000 live hourly reward + plays a virtual coin game
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyLiveMinutes: 60,
      lastRewardDate: "2026-12-03",
      monthlyLiveMinutes: 60,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 2250,
      todayTaskCoins: 2000,
      weeklyTaskCoins: 2000,
      lastRewardDate: "2026-12-03",
      lastLiveRewardClaimDate: "2026-12-03",
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertSucceeds(
    aliceDb.collection("transactions").doc("tx_reward_1").set({
      userId: ALICE_UID,
      type: "REWARD_CLAIM",
      coinsDelta: 2000,
      diamondsDelta: 0,
      amountUsd: 0,
      description: "Live Room 60m hourly reward",
      status: "COMPLETED",
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("transactions").doc("tx_game_1").set({
      userId: ALICE_UID,
      type: "GAME_PLAY",
      coinsDelta: 150,
      diamondsDelta: 0,
      amountUsd: 0,
      description: "Lucky Spin Wheel win",
      status: "COMPLETED",
      createdAt: now,
    })
  );

  // Excessive dailyLiveMinutes (>1440) fails validation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyLiveMinutes: 2000,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Bob cannot self-refer
  await assertFails(
    bobDb.collection("referrals").doc(BOB_UID).set({
      referrerId: BOB_UID,
      referrerName: "Bob",
      referrerStarId: "LS-BOB_VI",
      referredUserId: BOB_UID,
      referredUserName: "Bob",
      referredUserStarId: "LS-BOB_VI",
      rewardUsd: 25.0,
      requiredMonths: 1,
      minMonthlyLiveHours: 30,
      completedMonths: 0,
      currentMonthLiveMinutes: 0,
      status: "TRACKING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob binds Alice as referrer once and creates /referrals/{BOB_UID}
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      referredByUserId: ALICE_UID,
      referredByStarId: "LS-ALICE_",
      updatedAt: new Date(Date.now() - 700),
    })
  );
  // Cannot re-bind referredByUserId once set
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      referredByUserId: CHARLIE_UID,
      referredByStarId: "LS-CHAR",
      updatedAt: new Date(Date.now() - 650),
    })
  );

  await assertSucceeds(
    bobDb.collection("referrals").doc(BOB_UID).set({
      referrerId: ALICE_UID,
      referrerName: "Alice",
      referrerStarId: "LS-ALICE_",
      referredUserId: BOB_UID,
      referredUserName: "Bob",
      referredUserStarId: "LS-BOB_VI",
      rewardUsd: 25.0,
      requiredMonths: 1,
      minMonthlyLiveHours: 30,
      completedMonths: 0,
      currentMonthLiveMinutes: 0,
      status: "TRACKING",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Outsider Charlie cannot read Bob's referral record
  await assertFails(charlieDb.collection("referrals").doc(BOB_UID).get());

  // Referrer Alice and referred Bob can read their referral record
  await assertSucceeds(aliceDb.collection("referrals").where("referrerId", "==", ALICE_UID).get());
  await assertSucceeds(bobDb.collection("referrals").doc(BOB_UID).get());

  // Bob progresses live hours -> eligible after completing 1 month, but cannot self-mark PAID
  await assertSucceeds(
    bobDb.collection("referrals").doc(BOB_UID).update({
      currentMonthLiveMinutes: 1800,
      completedMonths: 1,
      status: "ELIGIBLE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("referrals").doc(BOB_UID).update({
      status: "PAID",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Admin approves and marks $25 referral PAID
  await assertSucceeds(
    adminDb.collection("referrals").doc(BOB_UID).update({
      status: "PAID",
      adminNote: "$25 USD referral bonus released",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Separate JazzCash/EasyPaisa/Bank/Binance USDT payout fields and PK likes/dislikes/senders work independently", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  // Save separate JazzCash, EasyPaisa, Bank Account, and Binance USDT fields concurrently without overwriting each other
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("info").set({
      userId: ALICE_UID,
      payoutMethod: "Bank Account",
      payoutAccount: "PK36MEZN0002810101234567",
      payoutAccountTitle: "Alice Bank Name",
      bankName: "Meezan Bank",
      jazzCashNumber: "03001112233",
      jazzCashName: "Alice JazzCash",
      easyPaisaNumber: "03451112233",
      easyPaisaName: "Alice EasyPaisa",
      bankAccountNumber: "PK36MEZN0002810101234567",
      bankAccountName: "Alice Bank Name",
      binanceUsdtAddress: "TQn9Y2khEsLJW1ChVWFMSMeRDow5KcbLSE",
      binanceUsdtName: "Alice Binance",
      binanceUsdtNetwork: "TRC20",
      payoutVerified: true,
      updatedAt: now,
    })
  );

  // Create LIVE room and start PK with initialized like/dislike counters
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("pk_react_room").set({
      hostId: ALICE_UID,
      hostName: "Alice Host",
      hostStarId: "LS-ALICE1",
      title: "PK Likes & Senders Show",
      category: "Music",
      coverKey: "stage",
      roomType: "LIVE",
      status: "LIVE",
      viewerCount: 5,
      totalDiamondsEarned: 0,
      maxGuestSeats: 4,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("pk_react_room").update({
      pkActive: true,
      pkMode: "VIDEO",
      pkOpponentId: BOB_UID,
      pkOpponentName: "Bob Challenger",
      pkOpponentAvatarUrl: "",
      pkOpponentRoomId: "",
      pkLabel: "Video PK",
      pkLeftScore: 0,
      pkRightScore: 0,
      pkLeftLikes: 0,
      pkLeftDislikes: 0,
      pkRightLikes: 0,
      pkRightDislikes: 0,
      pkUserReactions: {},
      pkEndsAtMillis: Date.now() + 180000,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Viewer sends PK gift with pkSide and senderAvatarUrl
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("pk_react_room").collection("messages").doc("gift_left_1").set({
      roomId: "pk_react_room",
      senderId: BOB_UID,
      senderName: "Bob Fan",
      senderStarId: "LS-BOB02",
      senderAvatarUrl: "avatar_1",
      text: "Sent Crown (100 coins)!",
      messageType: "GIFT",
      giftId: "crown",
      giftName: "Crown",
      giftCoins: 100,
      pkSide: "LEFT",
      createdAt: new Date(Date.now() - 600),
    })
  );

  // Invalid pkSide is rejected
  await assertFails(
    bobDb.collection("live_rooms").doc("pk_react_room").collection("messages").doc("gift_bad_side").set({
      roomId: "pk_react_room",
      senderId: BOB_UID,
      senderName: "Bob Fan",
      senderStarId: "LS-BOB02",
      text: "Sent Crown!",
      messageType: "GIFT",
      giftCoins: 100,
      pkSide: "MIDDLE",
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Viewer reacts with Like / Dislike on running PK
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("pk_react_room").update({
      pkLeftLikes: 1,
      pkRightDislikes: 1,
      pkUserReactions: { [`${BOB_UID}_LEFT`]: "LIKE", [`${BOB_UID}_RIGHT`]: "DISLIKE" },
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Negative like counts fail validation
  await assertFails(
    bobDb.collection("live_rooms").doc("pk_react_room").update({
      pkLeftLikes: -1,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Super Admin full platform control: users CRUD, rooms/gifts/tickets delete, agency create, and master switches", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID)));

  // Non-admin cannot update platform settings
  await assertFails(
    bobDb.collection("platform_settings").doc("global").set({
      gamesEnabled: false,
      maintenanceMode: true,
      updatedAt: now,
    })
  );

  // Admin saves full PlatformSettings including games, agencies, referrals, and maintenanceMessage
  await assertSucceeds(
    adminDb.collection("platform_settings").doc("global").set({
      defaultAgencyCommissionPercent: 12,
      platformFeePercent: 20,
      minWithdrawalDiamonds: 100000,
      maxWithdrawalDiamonds: 5000000,
      usdToInrRate: 280,
      withdrawalFeeUsd: 1.0,
      paymentGatewayLabel: "JazzCash • EasyPaisa • Bank • Binance USDT",
      depositHolderName: "Nash",
      paymentGatewayEnabled: true,
      gamesEnabled: true,
      gamesMinStakeCoins: 25,
      gamesMaxStakeCoins: 2500,
      agenciesEnabled: true,
      referralsEnabled: true,
      rewardsEnabled: true,
      maintenanceMode: false,
      maintenanceMessage: "Scheduled upgrade in progress.",
      welcomeCoins: 500,
      updatedAt: now,
    })
  );

  // Admin creates agency on behalf of Alice (different ownerId than ADMIN_UID)
  await assertSucceeds(
    adminDb.collection("agencies").doc("ag_admin_1").set({
      ownerId: ALICE_UID,
      ownerName: "Alice Star",
      name: "Royal Talent Agency",
      description: "Created by Super Admin",
      inviteCode: "LS9001",
      commissionRatePercent: 15,
      hostCount: 1,
      totalEarningsDiamonds: 0,
      status: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-admin cannot create an agency on behalf of another user
  await assertFails(
    bobDb.collection("agencies").doc("ag_spoof_1").set({
      ownerId: ALICE_UID,
      ownerName: "Alice Star",
      name: "Spoof Agency",
      description: "Not allowed",
      inviteCode: "LS9002",
      commissionRatePercent: 15,
      hostCount: 1,
      totalEarningsDiamonds: 0,
      status: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin updates full user profile and can delete a test user; Bob cannot delete Alice
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      displayName: "Bob VIP",
      userLevel: 25,
      hostVerified: true,
      role: "HOST",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  await assertSucceeds(adminDb.collection("users").doc(BOB_UID).delete());

  // Admin can delete gifts, rooms, agencies, and reports
  await assertSucceeds(
    adminDb.collection("gifts").doc("gift_del_1").set({
      name: "Temp Gift",
      category: "VIP",
      coinPrice: 100,
      diamondValue: 80,
      iconKey: "crown",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("gifts").doc("gift_del_1").delete());
  await assertSucceeds(adminDb.collection("gifts").doc("gift_del_1").delete());
  await assertSucceeds(adminDb.collection("agencies").doc("ag_admin_1").delete());
});

test("Lucky Play return gifting, auto-record logs, Gift Gallery, daily 5,550 task, and admin Lucky controls work securely", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set({
    ...validUserPayload(BOB_UID),
    coins: 10000,
  }));

  // Admin creates Lucky gift & saves Lucky Play platform settings
  await assertSucceeds(
    adminDb.collection("gifts").doc("lucky_pop_pass").set({
      name: "Pop Pass",
      category: "Lucky",
      coinPrice: 100,
      diamondValue: 80,
      iconKey: "pop_pass",
      active: true,
      luckyReturnEnabled: true,
      unlit: false,
      sortOrder: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("platform_settings").doc("config").set({
      defaultAgencyCommissionPercent: 10,
      platformFeePercent: 20,
      minWithdrawalDiamonds: 100000,
      maxWithdrawalDiamonds: 5000000,
      usdToInrRate: 270,
      withdrawalFeeUsd: 1.0,
      paymentGatewayLabel: "JazzCash • EasyPaisa • Bank • Binance USDT",
      paymentGatewayEnabled: true,
      maintenanceMode: false,
      welcomeCoins: 250,
      luckyPlayEnabled: true,
      luckyGiftTasksTargetCoins: 10000,
      luckyGiftTasksRewardCoins: 5550,
      luckyMaxMultiplier: 50,
      updatedAt: now,
    })
  );

  // Host creates live room
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("lucky_room_1").set({
      hostId: ALICE_UID,
      hostName: "Roop shehzadi",
      hostStarId: "LS-ALICE1",
      title: "Lucky Gift Party",
      category: "Music",
      coverKey: "stage",
      roomType: "LIVE",
      status: "LIVE",
      viewerCount: 2,
      totalDiamondsEarned: 0,
      maxGuestSeats: 4,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  // Bob sends 10x Pop Pass (1,000 coins) & gets 2,000 return coins (+1,000 net), gains XP, unlocks gallery item, and credits Alice diamonds
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      coins: 11000,
      totalGiftsSent: 10,
      xpPoints: 1000,
      unlockedGiftIds: ["lucky_pop_pass"],
      luckyPlaysCount: 1,
      luckyTotalWonCoins: 2000,
      dailyLuckyGiftSpentCoins: 1000,
      lastRewardDate: "2026-12-03",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).update({
      diamonds: 800,
      totalGiftsReceived: 1,
      updatedAt: new Date(Date.now() - 950),
    })
  );

  await assertSucceeds(
    bobDb.collection("live_rooms").doc("lucky_room_1").collection("messages").doc("lucky_msg_1").set({
      roomId: "lucky_room_1",
      senderId: BOB_UID,
      senderName: "Bob",
      senderStarId: "LS-BOB_VI",
      text: "Sent 10x Pop Pass • Lucky Play WON +2000 Coins (2x)!",
      messageType: "GIFT",
      giftId: "lucky_pop_pass",
      giftName: "Pop Pass",
      giftCoins: 1000,
      giftCount: 10,
      luckyReturnCoins: 2000,
      luckyMultiplierLabel: "2x",
      recipientId: ALICE_UID,
      recipientName: "Roop shehzadi",
      createdAt: new Date(Date.now() - 900),
    })
  );

  await assertSucceeds(
    bobDb.collection("transactions").doc("tx_lucky_reward_1").set({
      userId: BOB_UID,
      type: "LUCKY_GIFT_REWARD",
      coinsDelta: 2000,
      diamondsDelta: 0,
      amountUsd: 0,
      description: "Lucky Play 2x reward from 10x Pop Pass",
      status: "COMPLETED",
      createdAt: now,
    })
  );

  // Auto-record log inside users/{uid}/lucky_plays/{playId}
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("lucky_plays").doc("play_1").set({
      userId: BOB_UID,
      roomId: "lucky_room_1",
      roomTitle: "Lucky Gift Party",
      recipientId: ALICE_UID,
      recipientName: "Roop shehzadi",
      giftId: "lucky_pop_pass",
      giftName: "Pop Pass",
      giftIconKey: "pop_pass",
      quantity: 10,
      spentCoins: 1000,
      returnCoins: 2000,
      multiplierLabel: "2x",
      isLuckyPlay: true,
      createdAt: now,
    })
  );

  // Other user (Alice) cannot read, forge, or delete Bob's auto-recorded lucky_plays; Bob cannot mutate or delete play history
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("lucky_plays").doc("play_1").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("lucky_plays").doc("forged_play").set({
      userId: BOB_UID,
      roomId: "lucky_room_1",
      giftId: "lucky_pop_pass",
      giftName: "Pop Pass",
      quantity: 1,
      spentCoins: 100,
      returnCoins: 5000,
      isLuckyPlay: true,
      createdAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).collection("lucky_plays").doc("play_1").update({
      returnCoins: 999999,
    })
  );

  // Bob claims Daily Lucky Gift Tasks reward (5,550 coins)
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      coins: 16550,
      dailyLuckyGiftSpentCoins: 10000,
      todayTaskCoins: 5550,
      weeklyTaskCoins: 5550,
      lastLuckyTaskClaimDate: "2026-12-03",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bobDb.collection("transactions").doc("tx_lucky_task_1").set({
      userId: BOB_UID,
      type: "LUCKY_TASK_REWARD",
      coinsDelta: 5550,
      diamondsDelta: 0,
      amountUsd: 0,
      description: "Lucky Gift Tasks daily reward claimed (+5550 Coins)",
      status: "COMPLETED",
      createdAt: now,
    })
  );
});

test("Lucky Play category, Back-Gift Bag awards, free Bag sends, and Control Room menu toggles work securely", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set({
    ...validUserPayload(BOB_UID),
    coins: 5000,
  }));

  // Admin creates a Lucky Play catalog gift and configures Control Room settings
  await assertSucceeds(
    adminDb.collection("gifts").doc("lp_jackpot_crown").set({
      name: "Jackpot Crown",
      category: "Lucky Play",
      coinPrice: 200,
      diamondValue: 160,
      iconKey: "crown",
      active: true,
      luckyReturnEnabled: true,
      unlit: false,
      sortOrder: 15,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("platform_settings").doc("config").set({
      defaultAgencyCommissionPercent: 10,
      platformFeePercent: 20,
      minWithdrawalDiamonds: 100000,
      maxWithdrawalDiamonds: 5000000,
      usdToInrRate: 270,
      withdrawalFeeUsd: 1.0,
      paymentGatewayLabel: "JazzCash • EasyPaisa • Bank • Binance USDT",
      paymentGatewayEnabled: true,
      maintenanceMode: false,
      welcomeCoins: 250,
      luckyPlayEnabled: true,
      luckyBackGiftEnabled: true,
      luckyWinChancePercent: 85,
      luckyBackGiftChancePercent: 75,
      disabledGiftCategories: ["Fan Club"],
      luckyGiftTasksTargetCoins: 1000,
      luckyGiftTasksRewardCoins: 5550,
      luckyMaxMultiplier: 50,
      updatedAt: now,
    })
  );

  // Host starts live room
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("bag_room_1").set({
      hostId: ALICE_UID,
      hostName: "Alice Host",
      hostStarId: "LS-ALICE1",
      title: "Lucky Play Back-Gift Room",
      category: "Music",
      coverKey: "stage",
      roomType: "LIVE",
      status: "LIVE",
      viewerCount: 2,
      totalDiamondsEarned: 0,
      maxGuestSeats: 4,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );

  // Bob plays Lucky Play and wins return coins + 1 Back-Gift ("lucky_crown") in bagGiftCounts
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      coins: 5200,
      totalGiftsSent: 1,
      xpPoints: 100,
      luckyPlaysCount: 1,
      luckyTotalWonCoins: 400,
      dailyLuckyGiftSpentCoins: 200,
      lastRewardDate: "2026-12-03",
      bagGiftCounts: { lucky_crown: 1 },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("lucky_plays").doc("lp_backgift_1").set({
      userId: BOB_UID,
      roomId: "bag_room_1",
      roomTitle: "Lucky Play Back-Gift Room",
      recipientId: ALICE_UID,
      recipientName: "Alice Host",
      giftId: "lp_jackpot_crown",
      giftName: "Jackpot Crown",
      giftIconKey: "crown",
      quantity: 1,
      spentCoins: 200,
      returnCoins: 400,
      multiplierLabel: "2x",
      isLuckyPlay: true,
      backGiftId: "lucky_crown",
      backGiftName: "Crown",
      backGiftIconKey: "crown",
      fromBag: false,
      createdAt: now,
    })
  );

  // Non-admin (Alice) cannot forge Bob's bagGiftCounts
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      bagGiftCounts: { lucky_crown: 99 },
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Bob sends 1 free Back-Gift from Bag (spentCoins: 0, fromBag: true) & credits Alice diamonds
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      bagGiftCounts: {},
      totalGiftsSent: 2,
      updatedAt: new Date(Date.now() - 600),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).update({
      diamonds: 50,
      totalGiftsReceived: 1,
      updatedAt: new Date(Date.now() - 550),
    })
  );
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("bag_room_1").collection("messages").doc("bag_msg_1").set({
      roomId: "bag_room_1",
      senderId: BOB_UID,
      senderName: "Bob",
      senderStarId: "LS-BOB_VI",
      text: "Sent 1x Crown from Bag (Free Back-Gift)",
      messageType: "GIFT",
      giftId: "lucky_crown",
      giftName: "Crown",
      giftCoins: 100,
      giftCount: 1,
      luckyReturnCoins: 0,
      luckyMultiplierLabel: "",
      backGiftName: "",
      recipientId: ALICE_UID,
      recipientName: "Alice Host",
      createdAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bobDb.collection("transactions").doc("tx_bag_gift_1").set({
      userId: BOB_UID,
      type: "BAG_GIFT_SENT",
      coinsDelta: 0,
      diamondsDelta: 0,
      amountUsd: 0,
      description: "Sent 1x Crown from Bag to Alice Host (Free Back-Gift)",
      status: "COMPLETED",
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("lucky_plays").doc("lp_bag_send_1").set({
      userId: BOB_UID,
      roomId: "bag_room_1",
      roomTitle: "Lucky Play Back-Gift Room",
      recipientId: ALICE_UID,
      recipientName: "Alice Host",
      giftId: "lucky_crown",
      giftName: "Crown",
      giftIconKey: "crown",
      quantity: 1,
      spentCoins: 0,
      returnCoins: 0,
      multiplierLabel: "",
      isLuckyPlay: false,
      backGiftId: "",
      backGiftName: "",
      backGiftIconKey: "",
      fromBag: true,
      createdAt: now,
    })
  );
});

test("VIP Shop rides/frames purchase, gifting to hosts/users, Direct Chat GIFT messages, and VIP entrance banners enforce zero-trust rules", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID)));
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      coins: 200000,
      updatedAt: now,
    })
  );

  // Admin can toggle VIP Shop via platform_settings
  await assertSucceeds(
    adminDb.collection("platform_settings").doc("config").set({
      defaultAgencyCommissionPercent: 10,
      platformFeePercent: 20,
      minWithdrawalDiamonds: 100000,
      paymentGatewayLabel: "JazzCash • EasyPaisa • Bank • Binance USDT",
      paymentGatewayEnabled: true,
      maintenanceMode: false,
      welcomeCoins: 250,
      shopEnabled: true,
      updatedAt: now,
    })
  );

  // Non-admin cannot toggle platform_settings.shopEnabled
  await assertFails(
    bobDb.collection("platform_settings").doc("config").update({
      shopEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob buys Royal Lion (Sher - 50,000 coins) & equips it for self
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      coins: 150000,
      ownedShopItemIds: ["ride_lion"],
      equippedRideId: "ride_lion",
      updatedAt: new Date(Date.now() - 1500),
    })
  );
  await assertSucceeds(
    bobDb.collection("transactions").doc("tx_shop_self_1").set({
      userId: BOB_UID,
      counterpartyId: BOB_UID,
      type: "SHOP_PURCHASE",
      coinsDelta: -50000,
      diamondsDelta: 0,
      amountUsd: 0,
      description: "Bought Royal Lion (Sher) from VIP Shop",
      status: "COMPLETED",
      createdAt: now,
    })
  );

  // Bob gifts Golden Crown Frame (10,000 coins) to host Alice via isCounterUserUpdate
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      coins: 140000,
      updatedAt: new Date(Date.now() - 1200),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).update({
      ownedShopItemIds: ["frame_royal_gold"],
      updatedAt: new Date(Date.now() - 1100),
    })
  );
  await assertSucceeds(
    bobDb.collection("transactions").doc("tx_shop_gift_1").set({
      userId: BOB_UID,
      counterpartyId: ALICE_UID,
      type: "SHOP_GIFT",
      coinsDelta: -10000,
      diamondsDelta: 0,
      amountUsd: 0,
      description: "Gifted Golden Crown Frame to Alice",
      status: "COMPLETED",
      createdAt: now,
    })
  );

  // Bob cannot tamper with Alice's role, bio, or equippedFrameId while gifting a shop item
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      ownedShopItemIds: ["frame_royal_gold", "ride_car"],
      equippedFrameId: "frame_royal_gold",
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      ownedShopItemIds: ["frame_royal_gold", "ride_car", "ride_cycle"],
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Direct Chat conversation + GIFT message validation
  const convId = `${ALICE_UID}_${BOB_UID}`;
  await assertSucceeds(
    bobDb.collection("direct_conversations").doc(convId).set({
      participantIds: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      participantAvatars: {},
      lastMessage: "Sent 1x Crown (100 Coins)",
      lastSenderId: BOB_UID,
      unreadByUser: { [ALICE_UID]: 1, [BOB_UID]: 0 },
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("direct_conversations").doc(convId).collection("messages").doc("dm_gift_1").set({
      conversationId: convId,
      participantIds: [ALICE_UID, BOB_UID],
      senderId: BOB_UID,
      senderName: "Bob",
      recipientId: ALICE_UID,
      text: "Sent 1x Crown (100 Coins)",
      messageType: "GIFT",
      giftId: "lucky_crown",
      giftName: "Crown",
      giftCoins: 100,
      createdAt: now,
    })
  );
  // Spoofing senderId in Direct Chat GIFT fails
  await assertFails(
    aliceDb.collection("direct_conversations").doc(convId).collection("messages").doc("dm_gift_forged").set({
      conversationId: convId,
      participantIds: [ALICE_UID, BOB_UID],
      senderId: BOB_UID,
      senderName: "Bob",
      recipientId: ALICE_UID,
      text: "Sent forged gift",
      messageType: "GIFT",
      giftId: "lucky_crown",
      giftName: "Crown",
      giftCoins: 100,
      createdAt: now,
    })
  );

  // VIP Entrance Ride SYSTEM message in live_rooms
  await assertSucceeds(
    aliceDb.collection("live_rooms").doc("vip_room_1").set({
      hostId: ALICE_UID,
      hostName: "Alice Host",
      hostStarId: "LS-ALICE1",
      title: "Audio Party with VIP Entry",
      category: "Music",
      coverKey: "stage",
      roomType: "PARTY_VOICE",
      status: "LIVE",
      viewerCount: 1,
      totalDiamondsEarned: 0,
      maxGuestSeats: 8,
      mutedUserIds: [],
      blockedUserIds: [],
      moderatorIds: [],
      startedAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("live_rooms").doc("vip_room_1").collection("messages").doc("vip_entry_1").set({
      roomId: "vip_room_1",
      senderId: BOB_UID,
      senderName: "Bob",
      senderStarId: "LS-BOB_VI",
      text: "Bob arrived riding Royal Lion (Sher)!",
      messageType: "SYSTEM",
      giftCoins: 0,
      entryRideId: "ride_lion",
      entryRideName: "Royal Lion (Sher)",
      createdAt: now,
    })
  );
  // Outsider spoofing Bob's VIP entry system message fails
  await assertFails(
    aliceDb.collection("live_rooms").doc("vip_room_1").collection("messages").doc("vip_entry_forged").set({
      roomId: "vip_room_1",
      senderId: BOB_UID,
      senderName: "Bob",
      senderStarId: "LS-BOB_VI",
      text: "Spoofed entry",
      messageType: "SYSTEM",
      giftCoins: 0,
      entryRideId: "ride_lion",
      entryRideName: "Royal Lion (Sher)",
      createdAt: now,
    })
  );
});

test("Admin Merchant ID configuration and user deposits through Merchant ID enforce security rules", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID)));

  // Admin configures JazzCash, EasyPaisa, and Bank Merchant IDs
  await assertSucceeds(
    adminDb.collection("platform_settings").doc("config").set({
      defaultAgencyCommissionPercent: 10,
      platformFeePercent: 20,
      minWithdrawalDiamonds: 100000,
      paymentGatewayLabel: "JazzCash • EasyPaisa • Bank • Binance USDT",
      paymentGatewayEnabled: true,
      maintenanceMode: false,
      welcomeCoins: 250,
      depositHolderName: "Nash",
      depositJazzCashNumber: "03001234567",
      depositJazzCashMerchantId: "JC-MERCHANT-9081",
      depositEasyPaisaNumber: "03451234567",
      depositEasyPaisaMerchantId: "EP-MERCHANT-4412",
      depositBankAccountNumber: "PK12MEZN0002810104558899",
      depositBankName: "Meezan Bank",
      depositBankMerchantId: "BANK-MERCH-7710",
      updatedAt: now,
    })
  );

  // Non-admin cannot tamper with platform_settings Merchant IDs
  await assertFails(
    bobDb.collection("platform_settings").doc("config").update({
      depositJazzCashMerchantId: "FAKE-MERCH-000",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // User submits a JazzCash deposit paid via Merchant ID
  await assertSucceeds(
    bobDb.collection("deposits").doc("dep_merchant_jc_1").set({
      userId: BOB_UID,
      userName: "Bob",
      userStarId: "LS-BOB_VI",
      packageId: "pack_1000",
      packageTitle: "1,000 Coins",
      coins: 1000,
      bonusCoins: 100,
      priceUsd: 9.99,
      amountInr: 3000,
      paymentMethod: "JazzCash",
      receiverName: "Nash",
      receiverAccount: "03001234567",
      receiverMerchantId: "JC-MERCHANT-9081",
      cidNumber: "TID-778899",
      senderPhone: "03011122334",
      screenshotUrl: "file:///data/user/0/com.example/files/deposits/slip.jpg",
      status: "PENDING",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // User submits a Bank deposit paid purely via Bank Merchant ID (receiverAccount populated cleanly)
  await assertSucceeds(
    bobDb.collection("deposits").doc("dep_merchant_bank_1").set({
      userId: BOB_UID,
      userName: "Bob",
      userStarId: "LS-BOB_VI",
      packageId: "pack_1000",
      packageTitle: "1,000 Coins",
      coins: 1000,
      bonusCoins: 0,
      priceUsd: 9.99,
      amountInr: 3000,
      paymentMethod: "Bank Account",
      receiverName: "Nash",
      receiverAccount: "Merchant ID: BANK-MERCH-7710",
      receiverMerchantId: "BANK-MERCH-7710",
      cidNumber: "RAAST-112233",
      senderPhone: "03011122334",
      screenshotUrl: "file:///data/user/0/com.example/files/deposits/slip2.jpg",
      status: "PENDING",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Oversized receiverMerchantId (>80 chars) fails validation
  await assertFails(
    bobDb.collection("deposits").doc("dep_merchant_too_long").set({
      userId: BOB_UID,
      userName: "Bob",
      packageId: "pack_1000",
      packageTitle: "1,000 Coins",
      coins: 1000,
      bonusCoins: 0,
      priceUsd: 9.99,
      amountInr: 3000,
      paymentMethod: "EasyPaisa",
      receiverName: "Nash",
      receiverAccount: "03451234567",
      receiverMerchantId: "M".repeat(85),
      cidNumber: "TID-9911",
      senderPhone: "03011122334",
      screenshotUrl: "file:///slip.jpg",
      status: "PENDING",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );
});

