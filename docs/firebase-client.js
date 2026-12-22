import { VN_FIREBASE_CONFIG, VN_FIRESTORE_DATABASE_ID, VN_OWNER_EMAIL } from "./firebase-config.js?v=20261222v5";
import { STARTER_PROFILES, STARTER_POSTS, STARTER_PROJECTS, STARTER_JOBS } from "./data.js?v=20261222v5";

const LOCAL_KEY = "vn_digital_local_state_v3";

function loadLocalState() {
  try {
    const raw = localStorage.getItem(LOCAL_KEY);
    if (raw) return JSON.parse(raw);
  } catch (_) {}
  return {
    profile: {
      id: "local_guest_vn",
      userId: "local_guest_vn",
      fullName: "Creative Guest",
      username: "creative_guest",
      headline: "Creative Professional • VN Digital",
      bio: "Explore the unified VN Digital web & Android ecosystem. Sign in with Google to sync live with Cloud Firestore.",
      category: "Creative Advertising",
      specialization: "Creative Director",
      skills: ["Brand Strategy", "Art Direction", "UI/UX"],
      country: "United Kingdom",
      availability: "available",
      verificationLevel: "none",
      portfolioCount: 0,
      followersCount: 0
    },
    profiles: [...STARTER_PROFILES],
    posts: [...STARTER_POSTS],
    comments: {},
    projects: [...STARTER_PROJECTS],
    jobs: [...STARTER_JOBS],
    jobApps: [],
    teamApps: [],
    verificationReqs: [],
    conversations: [
      {
        id: "conv_welcome",
        memberUids: ["local_guest_vn", "vn_dir_1"],
        peerTitle: "Elena Vance • Creative Director",
        lastMessage: "Welcome to VN Digital! Connect and collaborate worldwide."
      }
    ],
    messages: {
      conv_welcome: [
        {
          id: "msg_1",
          senderId: "vn_dir_1",
          senderName: "Elena Vance",
          text: "Welcome to VN Digital! Your web and Android experience share one design and data architecture."
        }
      ]
    },
    notifications: [
      {
        id: "notif_welcome",
        recipientId: "local_guest_vn",
        title: "Welcome to VN Digital",
        body: "Enable browser notifications to stay synced with messages, jobs, and verification updates.",
        type: "system",
        read: false
      }
    ]
  };
}

function saveLocalState(state) {
  try {
    localStorage.setItem(LOCAL_KEY, JSON.stringify(state));
  } catch (_) {}
}

export class VnCloudBridge {
  constructor() {
    this.mode = "local"; // "cloud" | "local"
    this.user = null;
    this.fb = null;
    this.auth = null;
    this.db = null;
    this.unsubs = [];
    this.local = loadLocalState();
    this.onChange = () => {};
    this.onNewNotification = () => {};
    this.seenNotifIds = new Set();
    this.initError = "";
  }

  async init(onChange, onNewNotification) {
    this.onChange = onChange;
    this.onNewNotification = onNewNotification;

    try {
      const [appMod, authMod, fsMod] = await Promise.all([
        import("https://www.gstatic.com/firebasejs/11.0.2/firebase-app.js"),
        import("https://www.gstatic.com/firebasejs/11.0.2/firebase-auth.js"),
        import("https://www.gstatic.com/firebasejs/11.0.2/firebase-firestore.js")
      ]);
      const app = appMod.getApps().length ? appMod.getApp() : appMod.initializeApp(VN_FIREBASE_CONFIG);
      this.auth = authMod.getAuth(app);
      this.db = fsMod.initializeFirestore(app, {}, VN_FIRESTORE_DATABASE_ID);
      this.fb = { appMod, authMod, fsMod };

      authMod.onAuthStateChanged(this.auth, async (user) => {
        this.clearSubs();
        this.user = user;
        if (user) {
          this.mode = "cloud";
          await this.ensureUserDocs(user);
          this.subscribeCloud(user);
        } else {
          this.mode = "local";
        }
        this.onChange(this.getSnapshot());
      });
    } catch (err) {
      this.mode = "local";
      this.initError = err?.message || "Cloud SDK unavailable — running in Local Mode.";
    }
    this.onChange(this.getSnapshot());
  }

  clearSubs() {
    this.unsubs.forEach((fn) => { try { fn(); } catch (_) {} });
    this.unsubs = [];
  }

  isVerifiedOwner() {
    return (
      this.mode === "cloud" &&
      this.user &&
      this.user.emailVerified &&
      this.user.email === VN_OWNER_EMAIL
    );
  }

  getSnapshot() {
    return {
      mode: this.mode,
      user: this.user,
      isOwner: this.isVerifiedOwner(),
      initError: this.initError,
      profile: this.local.profile,
      profiles: this.local.profiles,
      posts: this.local.posts,
      comments: this.local.comments,
      projects: this.local.projects,
      jobs: this.local.jobs,
      jobApps: this.local.jobApps,
      teamApps: this.local.teamApps,
      verificationReqs: this.local.verificationReqs,
      conversations: this.local.conversations,
      messages: this.local.messages,
      notifications: this.local.notifications
    };
  }

  async signInWithGoogle() {
    if (!this.auth || !this.fb) {
      throw new Error("Firebase Auth is still loading. Please retry.");
    }
    const provider = new this.fb.authMod.GoogleAuthProvider();
    provider.setCustomParameters({ prompt: "select_account" });
    try {
      await this.fb.authMod.signInWithPopup(this.auth, provider);
    } catch (err) {
      if (err?.code === "auth/unauthorized-domain") {
        throw new Error(
          `Add "${window.location.hostname}" to Firebase Console → Authentication → Settings → Authorized domains.`
        );
      }
      throw err;
    }
  }

  async signOutUser() {
    if (this.auth && this.fb) {
      await this.fb.authMod.signOut(this.auth);
    }
    this.clearSubs();
    this.user = null;
    this.mode = "local";
    this.onChange(this.getSnapshot());
  }

  async ensureUserDocs(user) {
    const { doc, getDoc, setDoc, serverTimestamp } = this.fb.fsMod;
    try {
      const userRef = doc(this.db, "users", user.uid);
      const userSnap = await getDoc(userRef);
      if (!userSnap.exists()) {
        await setDoc(userRef, {
          userId: user.uid,
          email: user.email || "",
          accountType: "professional",
          country: "United Kingdom",
          preferredLanguage: document.documentElement.lang === "ar" ? "ar" : "en",
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
      }
      const profRef = doc(this.db, "publicProfiles", user.uid);
      const profSnap = await getDoc(profRef);
      if (!profSnap.exists()) {
        const cleanHandle = (user.displayName || "creator")
          .toLowerCase()
          .replace(/[^a-z0-9_]/g, "")
          .slice(0, 18) || "creator";
        await setDoc(profRef, {
          userId: user.uid,
          fullName: user.displayName || "Creative Member",
          username: `${cleanHandle}_${user.uid.slice(0, 4)}`,
          headline: "Creative Professional • VN Digital",
          bio: "Connected across VN Digital Android & Web.",
          category: "Creative Advertising",
          specialization: "Creative Director",
          skills: ["Brand Strategy", "Art Direction"],
          country: "United Kingdom",
          availability: "available",
          verificationLevel: "none",
          portfolioCount: 0,
          followersCount: 0,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
      }
    } catch (err) {
      console.warn("ensureUserDocs warning:", err);
    }
  }

  subscribeCloud(user) {
    const { collection, doc, query, where, orderBy, limit, onSnapshot } = this.fb.fsMod;

    this.unsubs.push(
      onSnapshot(doc(this.db, "publicProfiles", user.uid), (snap) => {
        if (snap.exists()) {
          this.local.profile = { id: snap.id, ...snap.data() };
          this.onChange(this.getSnapshot());
        }
      }, () => {})
    );

    this.unsubs.push(
      onSnapshot(query(collection(this.db, "publicProfiles"), limit(40)), (snap) => {
        const items = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        if (items.length) this.local.profiles = items;
        this.onChange(this.getSnapshot());
      }, () => {})
    );

    this.unsubs.push(
      onSnapshot(query(collection(this.db, "posts"), orderBy("createdAt", "desc"), limit(40)), (snap) => {
        this.local.posts = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        this.onChange(this.getSnapshot());
      }, () => {})
    );

    this.unsubs.push(
      onSnapshot(
        query(collection(this.db, "portfolioProjects"), where("visibility", "==", "public"), limit(40)),
        (snap) => {
          this.local.projects = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
          this.onChange(this.getSnapshot());
        },
        () => {}
      )
    );

    this.unsubs.push(
      onSnapshot(query(collection(this.db, "jobs"), where("status", "==", "open"), limit(40)), (snap) => {
        this.local.jobs = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        this.onChange(this.getSnapshot());
      }, () => {})
    );

    this.unsubs.push(
      onSnapshot(
        query(collection(this.db, "jobApplications"), where("applicantId", "==", user.uid)),
        (snap) => {
          this.local.jobApps = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
          this.onChange(this.getSnapshot());
        },
        () => {}
      )
    );

    this.unsubs.push(
      onSnapshot(
        query(collection(this.db, "teamApplications"), where("applicantId", "==", user.uid)),
        (snap) => {
          this.local.teamApps = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
          this.onChange(this.getSnapshot());
        },
        () => {}
      )
    );

    this.unsubs.push(
      onSnapshot(
        query(collection(this.db, "verificationRequests"), where("applicantId", "==", user.uid)),
        (snap) => {
          this.local.verificationReqs = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
          this.onChange(this.getSnapshot());
        },
        () => {}
      )
    );

    this.unsubs.push(
      onSnapshot(
        query(collection(this.db, "conversations"), where("memberUids", "array-contains", user.uid)),
        (snap) => {
          this.local.conversations = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
          this.onChange(this.getSnapshot());
        },
        () => {}
      )
    );

    let firstNotifLoad = true;
    this.unsubs.push(
      onSnapshot(
        query(collection(this.db, "notifications"), where("recipientId", "==", user.uid), limit(40)),
        (snap) => {
          const items = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
          if (!firstNotifLoad) {
            for (const item of items) {
              if (!item.read && !this.seenNotifIds.has(item.id)) {
                this.onNewNotification(item);
              }
            }
          }
          items.forEach((item) => this.seenNotifIds.add(item.id));
          firstNotifLoad = false;
          this.local.notifications = items;
          this.onChange(this.getSnapshot());
        },
        () => {}
      )
    );
  }

  async createPost({ title, body, category, postType, imageKey }) {
    const p = this.local.profile;
    if (this.mode === "cloud" && this.user) {
      const { collection, addDoc, serverTimestamp } = this.fb.fsMod;
      await addDoc(collection(this.db, "posts"), {
        authorId: this.user.uid,
        authorName: p.fullName,
        authorUsername: p.username,
        authorHeadline: p.headline,
        authorVerification: p.verificationLevel || "none",
        category,
        postType,
        title,
        body,
        imageKey: imageKey || "",
        likesCount: 0,
        commentsCount: 0,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      return;
    }
    this.local.posts.unshift({
      id: `post_${Date.now()}`,
      authorId: p.userId,
      authorName: p.fullName,
      authorUsername: p.username,
      authorHeadline: p.headline,
      authorVerification: p.verificationLevel || "none",
      category,
      postType,
      title,
      body,
      imageKey: imageKey || "",
      likesCount: 0,
      commentsCount: 0
    });
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  async likePost(post) {
    if (this.mode === "cloud" && this.user) {
      const { doc, updateDoc, increment, serverTimestamp } = this.fb.fsMod;
      await updateDoc(doc(this.db, "posts", post.id), {
        likesCount: increment(1),
        updatedAt: serverTimestamp()
      });
      return;
    }
    const target = this.local.posts.find((x) => x.id === post.id);
    if (target) target.likesCount = (target.likesCount || 0) + 1;
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  async createProject({ title, category, description, clientType, tools, skills, imageKey }) {
    const slug = title.toLowerCase().replace(/[^a-z0-9]+/g, "-").replace(/^-|-$/g, "") || "project";
    if (this.mode === "cloud" && this.user) {
      const { collection, addDoc, serverTimestamp } = this.fb.fsMod;
      await addDoc(collection(this.db, "portfolioProjects"), {
        ownerId: this.user.uid,
        ownerName: this.local.profile.fullName,
        slug,
        title,
        category,
        description,
        clientType: clientType || "Independent",
        tools,
        skills,
        imageKey: imageKey || "branding",
        visibility: "public",
        featured: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      return;
    }
    this.local.projects.unshift({
      id: `proj_${Date.now()}`,
      ownerId: this.local.profile.userId,
      ownerName: this.local.profile.fullName,
      slug,
      title,
      category,
      description,
      clientType: clientType || "Independent",
      tools,
      skills,
      imageKey: imageKey || "branding",
      visibility: "public",
      featured: false
    });
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  async createJob({ companyName, title, specialization, description, requiredSkills, country, workMode, compensationRange }) {
    if (this.mode === "cloud" && this.user) {
      const { collection, addDoc, serverTimestamp } = this.fb.fsMod;
      await addDoc(collection(this.db, "jobs"), {
        posterId: this.user.uid,
        companyName,
        title,
        specialization,
        description,
        requiredSkills,
        country,
        workMode,
        compensationRange: compensationRange || "",
        status: "open",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      return;
    }
    this.local.jobs.unshift({
      id: `job_${Date.now()}`,
      posterId: this.local.profile.userId,
      companyName,
      title,
      specialization,
      description,
      requiredSkills,
      country,
      workMode,
      compensationRange: compensationRange || "",
      status: "open"
    });
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  async applyToJob(job, coverMessage, portfolioUrl) {
    if (this.mode === "cloud" && this.user) {
      const { collection, addDoc, serverTimestamp } = this.fb.fsMod;
      await addDoc(collection(this.db, "jobApplications"), {
        jobId: job.id,
        jobTitle: job.title,
        applicantId: this.user.uid,
        applicantName: this.local.profile.fullName,
        posterId: job.posterId,
        coverMessage,
        portfolioUrl: portfolioUrl || "",
        status: "submitted",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      return;
    }
    this.local.jobApps.unshift({
      id: `japp_${Date.now()}`,
      jobId: job.id,
      jobTitle: job.title,
      applicantId: this.local.profile.userId,
      applicantName: this.local.profile.fullName,
      status: "submitted"
    });
    this.pushLocalNotification("Application Submitted", `Applied to ${job.title} at ${job.companyName}.`);
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  async sendMessage(convId, text) {
    const p = this.local.profile;
    if (this.mode === "cloud" && this.user) {
      const conv = this.local.conversations.find((c) => c.id === convId);
      if (!conv) return;
      const { collection, addDoc, doc, updateDoc, serverTimestamp } = this.fb.fsMod;
      await addDoc(collection(this.db, "conversations", convId, "messages"), {
        memberUids: conv.memberUids,
        senderId: this.user.uid,
        senderName: p.fullName,
        text,
        createdAt: serverTimestamp()
      });
      await updateDoc(doc(this.db, "conversations", convId), {
        lastMessage: text.slice(0, 500),
        updatedAt: serverTimestamp()
      });
      return;
    }
    if (!this.local.messages[convId]) this.local.messages[convId] = [];
    this.local.messages[convId].push({
      id: `m_${Date.now()}`,
      senderId: p.userId,
      senderName: p.fullName,
      text
    });
    const conv = this.local.conversations.find((c) => c.id === convId);
    if (conv) conv.lastMessage = text;
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  async startConversation(peer) {
    const uid = this.mode === "cloud" && this.user ? this.user.uid : this.local.profile.userId;
    const existing = this.local.conversations.find(
      (c) => c.memberUids?.includes(peer.userId) && c.memberUids?.includes(uid)
    );
    if (existing) return existing.id;

    if (this.mode === "cloud" && this.user) {
      const { collection, addDoc, serverTimestamp } = this.fb.fsMod;
      const ref = await addDoc(collection(this.db, "conversations"), {
        memberUids: [uid, peer.userId],
        peerTitle: `${peer.fullName} • ${peer.specialization}`,
        lastMessage: "Conversation started",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      return ref.id;
    }
    const id = `conv_${Date.now()}`;
    this.local.conversations.unshift({
      id,
      memberUids: [uid, peer.userId],
      peerTitle: `${peer.fullName} • ${peer.specialization}`,
      lastMessage: "Conversation started"
    });
    this.local.messages[id] = [];
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
    return id;
  }

  subscribeMessages(convId, onMessages) {
    if (this.mode === "cloud" && this.user) {
      const { collection, query, orderBy, onSnapshot } = this.fb.fsMod;
      return onSnapshot(
        query(collection(this.db, "conversations", convId, "messages"), orderBy("createdAt", "asc")),
        (snap) => onMessages(snap.docs.map((d) => ({ id: d.id, ...d.data() }))),
        () => {}
      );
    }
    onMessages(this.local.messages[convId] || []);
    return () => {};
  }

  async updateProfile(patch) {
    if (this.mode === "cloud" && this.user) {
      const { doc, updateDoc, serverTimestamp } = this.fb.fsMod;
      await updateDoc(doc(this.db, "publicProfiles", this.user.uid), {
        ...patch,
        updatedAt: serverTimestamp()
      });
      return;
    }
    this.local.profile = { ...this.local.profile, ...patch };
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  async submitTeamApplication({ specialization, experienceYears, skills, portfolioUrl, message }) {
    if (this.mode === "cloud" && this.user) {
      const { collection, addDoc, serverTimestamp } = this.fb.fsMod;
      await addDoc(collection(this.db, "teamApplications"), {
        applicantId: this.user.uid,
        applicantName: this.local.profile.fullName,
        specialization,
        experienceYears: Number(experienceYears) || 0,
        skills,
        portfolioUrl,
        message,
        status: "submitted",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      return;
    }
    this.local.teamApps.unshift({
      id: `ta_${Date.now()}`,
      specialization,
      experienceYears: Number(experienceYears) || 0,
      status: "submitted",
      message
    });
    this.pushLocalNotification("VN Team Application", "Your application is being reviewed by the VN team.");
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  async submitVerificationRequest({ requestedLevel, evidenceSummary, portfolioUrl }) {
    if (this.mode === "cloud" && this.user) {
      const { collection, addDoc, serverTimestamp } = this.fb.fsMod;
      await addDoc(collection(this.db, "verificationRequests"), {
        applicantId: this.user.uid,
        applicantName: this.local.profile.fullName,
        requestedLevel,
        evidenceSummary,
        portfolioUrl,
        status: "pending",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
      return;
    }
    this.local.verificationReqs.unshift({
      id: `vr_${Date.now()}`,
      requestedLevel,
      status: "pending"
    });
    this.pushLocalNotification("Verification Requested", `Your ${requestedLevel} request is pending review.`);
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  async markNotificationRead(id) {
    if (this.mode === "cloud" && this.user) {
      const { doc, updateDoc } = this.fb.fsMod;
      await updateDoc(doc(this.db, "notifications", id), { read: true });
      return;
    }
    const target = this.local.notifications.find((n) => n.id === id);
    if (target) target.read = true;
    saveLocalState(this.local);
    this.onChange(this.getSnapshot());
  }

  pushLocalNotification(title, body) {
    const item = {
      id: `notif_${Date.now()}`,
      recipientId: this.local.profile.userId,
      title,
      body,
      type: "system",
      read: false
    };
    this.local.notifications.unshift(item);
    saveLocalState(this.local);
    this.onNewNotification(item);
    this.onChange(this.getSnapshot());
  }
}
