import { CATEGORIES, ALL_ROLES, COUNTRIES, QUICK_ROLES, DICT } from "./data.js?v=20261222v5";
import { VnCloudBridge } from "./firebase-client.js?v=20261222v5";
import { VN_OFFICIAL_DOMAIN, VN_OWNER_EMAIL, VN_RELEASES_URL } from "./firebase-config.js?v=20261222v5";

// Support serving from BOTH repo root ("docs/...") AND ./docs ("./")
const ASSET_BASE = document.body.dataset.assetBase || "assets";

const IMAGE_MAP = {
  cover: `${ASSET_BASE}/og/vn-social-cover.png`,
  branding: `${ASSET_BASE}/images/branding.jpg`,
  campaign: `${ASSET_BASE}/images/campaign.jpg`,
  digital: `${ASSET_BASE}/images/digital.jpg`
};

const bridge = new VnCloudBridge();
let snap = bridge.getSnapshot();
let lang = localStorage.getItem("vn_lang") === "ar" ? "ar" : "en";
let reducedMotion = localStorage.getItem("vn_reduced_motion") === "1";
let route = "feed";
let dirQuery = "";
let dirCategory = "ALL";
let portfolioFilter = "All";
let activeConvId = "conv_welcome";

const PORTFOLIO_FILTERS = ["All", "Advertising", "UI/UX", "Motion", "Branding", "Photography"];

function matchesPortfolioCategory(project, filter) {
  if (filter === "All") return true;
  const cat = String(project.category || "").toLowerCase();
  const blob = [
    project.category || "",
    project.title || "",
    project.description || "",
    ...(project.skills || []),
    ...(project.tools || [])
  ].join(" ").toLowerCase();
  if (filter === "Advertising") return cat.includes("advertis") || blob.includes("campaign") || blob.includes("advertis") || blob.includes("marketing");
  if (filter === "UI/UX") return cat.includes("ui/ux") || blob.includes("ui/ux") || blob.includes("ui systems") || blob.includes("figma");
  if (filter === "Motion") return cat.includes("motion") || cat.includes("video") || blob.includes("motion") || blob.includes("3d") || blob.includes("after effects") || blob.includes("cinema 4d");
  if (filter === "Branding") return cat.includes("brand") || cat === "design" || blob.includes("brand identity") || blob.includes("packaging") || blob.includes("identity");
  if (filter === "Photography") return cat.includes("photo") || blob.includes("photo") || blob.includes("editorial") || blob.includes("lighting");
  return cat.includes(filter.toLowerCase());
}
let msgUnsub = null;
let activeMessages = [];
let notifBannerDismissed = localStorage.getItem("vn_notif_banner_dismissed") === "1";

const t = (key) => DICT[lang][key] || key;
const esc = (s = "") =>
  String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
const initials = (name = "VN") =>
  name.trim().split(/\s+/).filter(Boolean).slice(0, 2).map((w) => w[0].toUpperCase()).join("") || "VN";
const highlight = (text, q) => {
  const safe = esc(text);
  const trimmed = q.trim();
  if (!trimmed) return safe;
  const rx = new RegExp(`(${trimmed.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")})`, "gi");
  return safe.replace(rx, "<mark>$1</mark>");
};

const toastEl = document.getElementById("toast");
function toast(msg) {
  toastEl.textContent = msg;
  toastEl.classList.add("is-show");
  setTimeout(() => toastEl.classList.remove("is-show"), 2800);
}

// --- PWA Service Worker & Web Push Notifications ---
let swReg = null;
if ("serviceWorker" in navigator) {
  const swUrl = document.body.dataset.swPath || "./sw.js";
  navigator.serviceWorker.register(swUrl).then((reg) => { swReg = reg; }).catch(() => {});
}

function getNotifPermission() {
  if (!("Notification" in window)) return "unsupported";
  return Notification.permission; // "default" | "granted" | "denied"
}

async function requestBrowserNotifications() {
  if (!("Notification" in window)) {
    toast(lang === "ar" ? "هذا المتصفح لا يدعم إشعارات الويب." : "Browser notifications not supported.");
    return;
  }
  const result = await Notification.requestPermission();
  if (result === "granted") {
    showBrowserAlert("VN DIGITAL", lang === "ar" ? "تم تفعيل إشعارات الموقع بنجاح." : "Web notifications are now active.");
    toast(t("notifEnabled"));
  } else {
    toast(t("notifDenied"));
  }
  renderApp();
}

function showBrowserAlert(title, body) {
  if (getNotifPermission() !== "granted") return;
  const icon = `${ASSET_BASE}/brand/vn-logo.png`;
  try {
    if (swReg && swReg.showNotification) {
      swReg.showNotification(title, { body, icon, badge: icon, dir: lang === "ar" ? "rtl" : "ltr" });
    } else {
      new Notification(title, { body, icon });
    }
  } catch (_) {}
}

// --- Splash Sequence ---
const splashEl = document.getElementById("splash");
const hideSplash = () => splashEl?.classList.add("is-hidden");
document.getElementById("skipSplash")?.addEventListener("click", hideSplash);
const prefersReduced = reducedMotion || window.matchMedia("(prefers-reduced-motion: reduce)").matches;
setTimeout(hideSplash, prefersReduced ? 350 : 1700);

// --- Drawer Helpers ---
const drawerEl = document.getElementById("appDrawer");
const drawerBackdrop = document.getElementById("drawerBackdrop");
const openDrawer = () => { drawerEl.classList.add("is-open"); drawerBackdrop.classList.add("is-open"); };
const closeDrawer = () => { drawerEl.classList.remove("is-open"); drawerBackdrop.classList.remove("is-open"); };
document.getElementById("menuToggle")?.addEventListener("click", openDrawer);
document.getElementById("drawerClose")?.addEventListener("click", closeDrawer);
drawerBackdrop?.addEventListener("click", closeDrawer);

function navigate(nextRoute) {
  route = nextRoute;
  closeDrawer();
  renderApp();
  window.scrollTo({ top: 0, behavior: "smooth" });
}

// --- Verification Badge ---
function badgeHtml(level) {
  if (level === "vn_owner") return `<span class="tag tag--red">OWNER</span>`;
  if (level === "vn_team") return `<span class="tag tag--red">VN TEAM</span>`;
  if (level === "professional") return `<span class="tag tag--gold">VERIFIED</span>`;
  if (level === "identity") return `<span class="tag tag--blue">ID VERIFIED</span>`;
  return "";
}

// --- Modal System ---
const modalBackdrop = document.getElementById("modalBackdrop");
const modalBody = document.getElementById("modalBody");
function openModal(html, onBind) {
  modalBody.innerHTML = html;
  modalBackdrop.classList.add("is-open");
  onBind?.(modalBody);
}
function closeModal() {
  modalBackdrop.classList.remove("is-open");
  modalBody.innerHTML = "";
}
modalBackdrop?.addEventListener("click", (e) => {
  if (e.target === modalBackdrop) closeModal();
});

// --- Topbar & Drawer Rendering ---
function renderChrome() {
  document.documentElement.lang = lang;
  document.documentElement.dir = lang === "ar" ? "rtl" : "ltr";

  const unread = (snap.notifications || []).filter((n) => !n.read).length;
  const bellBadge = document.getElementById("bellBadge");
  if (bellBadge) {
    bellBadge.textContent = String(unread);
    bellBadge.hidden = unread === 0;
  }

  const syncPill = document.getElementById("syncPill");
  if (syncPill) {
    syncPill.className = `sync-pill ${snap.mode === "cloud" ? "is-live" : ""}`;
    syncPill.innerHTML = `<span class="dot"></span><span class="label-text">${esc(snap.mode === "cloud" ? t("syncLive") : t("syncLocal"))}</span>`;
  }

  const avatarBtn = document.getElementById("avatarBtn");
  if (avatarBtn) avatarBtn.textContent = initials(snap.profile?.fullName);

  const navItems = [
    ["feed", t("navFeed")],
    ["discovery", t("navDiscovery")],
    ["portfolio", t("navPortfolio")],
    ["jobs", t("navJobs")],
    ["messages", t("navMessages")],
    ["settings", t("navSettings")]
  ];

  const desktopNav = document.getElementById("desktopNav");
  if (desktopNav) {
    desktopNav.innerHTML = navItems
      .map(([id, label]) => `<button type="button" class="nav-pill ${route === id ? "is-active" : ""}" data-route="${id}">${esc(label)}</button>`)
      .join("");
    desktopNav.querySelectorAll("[data-route]").forEach((el) =>
      el.addEventListener("click", () => navigate(el.dataset.route))
    );
  }

  const drawerProfile = document.getElementById("drawerProfile");
  if (drawerProfile) {
    drawerProfile.innerHTML = `
      <div class="avatar avatar--verified">${esc(initials(snap.profile?.fullName))}</div>
      <div>
        <strong>${esc(snap.profile?.fullName || "Creative Guest")}</strong>
        <div style="font-size:0.78rem;color:var(--vn-gray)" dir="ltr">@${esc(snap.profile?.username || "guest")}</div>
      </div>
    `;
    drawerProfile.onclick = () => navigate("profile");
  }

  const drawerNav = document.getElementById("drawerNav");
  if (drawerNav) {
    const allDrawer = [
      ...navItems,
      ["notifications", `${t("navNotifications")}${unread ? ` (${unread})` : ""}`],
      ["profile", t("navProfile")]
    ];
    drawerNav.innerHTML = allDrawer
      .map(([id, label]) => `<button type="button" class="drawer__item ${route === id ? "is-active" : ""}" data-route="${id}">${esc(label)}</button>`)
      .join("");
    drawerNav.querySelectorAll("[data-route]").forEach((el) =>
      el.addEventListener("click", () => navigate(el.dataset.route))
    );
  }

  document.getElementById("langToggleBtn").textContent = t("langToggle");
}

// --- Notification Banner ---
function notifBannerHtml() {
  if (getNotifPermission() !== "default" || notifBannerDismissed || route === "settings") return "";
  return `
    <div class="notif-banner">
      <div class="notif-banner__copy">
        <strong>${esc(t("notifBannerTitle"))}</strong>
        <span>${esc(t("notifBannerBody"))}</span>
      </div>
      <div class="notif-banner__actions">
        <button type="button" class="btn btn--primary btn--sm" id="bannerEnableNotif">${esc(t("notifEnable"))}</button>
        <button type="button" class="btn btn--ghost btn--sm" id="bannerDismissNotif">${esc(t("notifLater"))}</button>
      </div>
    </div>
  `;
}

// --- Screen Renderers ---
function renderFeed() {
  return `
    ${notifBannerHtml()}
    <div class="hero-card">
      <img src="${IMAGE_MAP.cover}" alt="VN Digital Official Banner" class="hero-card__img" />
      <div class="hero-card__overlay">
        <div class="hero-card__kicker" dir="ltr">CREATE. CONNECT. INSPIRE.</div>
        <div class="hero-card__title">${esc(lang === "ar" ? "إضاءة VN الإبداعية" : "VN Creative Spotlight")}</div>
        <div class="hero-card__sub">${esc(lang === "ar" ? "مرتبط مباشرةً مع تطبيق VN Digital — انشر، تواصل، وشارك أعمالك." : "Live-synced with the VN Digital Android app — publish, connect, and inspire.")}</div>
      </div>
    </div>
    <div class="section-head">
      <div><h2>${esc(t("navFeed"))}</h2><p>${snap.posts.length} ${esc(lang === "ar" ? "منشور" : "posts")}</p></div>
      <button type="button" class="btn btn--primary" id="newPostBtn">${esc(t("newPost"))}</button>
    </div>
    ${snap.posts.map((p) => `
      <article class="vn-card">
        <div class="post-head">
          <div class="avatar ${p.authorVerification !== "none" ? "avatar--verified" : ""}">${esc(initials(p.authorName))}</div>
          <div style="flex:1">
            <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap">
              <strong>${esc(p.authorName)}</strong>
              ${badgeHtml(p.authorVerification)}
            </div>
            <div style="font-size:0.78rem;color:var(--vn-gray)">${esc(p.authorHeadline)}</div>
          </div>
          <span class="tag tag--red">${esc(p.category)}</span>
        </div>
        <h3 style="font-family:var(--font-display);font-size:1.1rem">${esc(p.title)}</h3>
        <p style="color:var(--vn-gray);font-size:0.92rem">${esc(p.body)}</p>
        ${p.imageKey && IMAGE_MAP[p.imageKey] ? `<img src="${IMAGE_MAP[p.imageKey]}" alt="${esc(p.title)}" class="post-img" />` : ""}
        <div class="post-actions">
          <button type="button" class="btn btn--ghost btn--sm" data-like="${esc(p.id)}">♥ ${esc(t("like"))} (${p.likesCount || 0})</button>
          <button type="button" class="btn btn--ghost btn--sm" data-share="${esc(`${VN_OFFICIAL_DOMAIN}/#/post/${p.id}`)}">↗ ${esc(t("share"))}</button>
        </div>
      </article>
    `).join("")}
  `;
}

function renderDiscovery() {
  const q = dirQuery.trim().toLowerCase();
  const roleMatches = ALL_ROLES.filter(
    (r) => !q || r.role.toLowerCase().includes(q) || r.category.toLowerCase().includes(q)
  );
  const visibleRoles = dirCategory === "ALL" ? roleMatches : roleMatches.filter((r) => r.category === dirCategory);
  const profiles = snap.profiles.filter((p) => {
    const mc = dirCategory === "ALL" || p.category.toLowerCase() === dirCategory.toLowerCase();
    const mq = !q ||
      p.fullName.toLowerCase().includes(q) ||
      p.username.toLowerCase().includes(q) ||
      p.specialization.toLowerCase().includes(q) ||
      p.category.toLowerCase().includes(q) ||
      p.country.toLowerCase().includes(q) ||
      (p.skills || []).some((s) => s.toLowerCase().includes(q));
    return mc && mq;
  });

  const maxCount = Math.max(1, ...Object.keys(CATEGORIES).map((c) => snap.profiles.filter((p) => p.category === c).length));

  return `
    ${notifBannerHtml()}
    <div class="section-head">
      <div><h2>${esc(t("navDiscovery"))}</h2><p>${visibleRoles.length}/${ALL_ROLES.length} ${esc(lang === "ar" ? "تخصصاً" : "roles")} • ${profiles.length} ${esc(lang === "ar" ? "محترفاً" : "professionals")}</p></div>
      ${dirQuery || dirCategory !== "ALL" ? `<button type="button" class="btn btn--ghost btn--sm" id="resetDirBtn">${esc(t("reset"))}</button>` : ""}
    </div>
    <div class="search-bar">
      <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"></circle><path d="m21 21-4.3-4.3"></path></svg>
      <input id="dirSearchInput" type="search" value="${esc(dirQuery)}" placeholder="${esc(t("searchHint"))}" />
      ${dirQuery ? `<button type="button" class="clear-btn" id="dirClearBtn" aria-label="Clear">&times;</button>` : ""}
    </div>
    <div class="chip-row">
      <button type="button" class="chip ${dirCategory === "ALL" ? "is-active" : ""}" data-cat="ALL">${esc(t("all"))} (${roleMatches.length})</button>
      ${Object.keys(CATEGORIES).map((cat) => {
        const count = roleMatches.filter((r) => r.category === cat).length;
        return `<button type="button" class="chip ${dirCategory === cat ? "is-active" : ""}" data-cat="${esc(cat)}">${esc(cat)} (${count})</button>`;
      }).join("")}
    </div>
    <div class="chip-row">
      ${QUICK_ROLES.map((r) => `<button type="button" class="tag ${dirQuery.toLowerCase() === r.toLowerCase() ? "tag--red" : ""}" style="cursor:pointer;min-height:34px;padding:0 12px" data-quick-role="${esc(r)}">${esc(r)}</button>`).join("")}
    </div>
    <div class="vn-card">
      <strong style="font-family:var(--font-display)">${esc(lang === "ar" ? "دليل التخصصات الإبداعية (34)" : "Creative Roles Directory (34)")}</strong>
      <div class="roles-grid">
        ${visibleRoles.length ? visibleRoles.map((r) => `
          <button type="button" class="role-tile ${dirQuery.toLowerCase() === r.role.toLowerCase() ? "is-selected" : ""}" data-quick-role="${esc(r.role)}">
            <span>${highlight(r.category.toUpperCase(), dirQuery)}</span>
            <strong>${highlight(r.role, dirQuery)}</strong>
          </button>
        `).join("") : `<p style="color:var(--vn-gray)">${esc(lang === "ar" ? "لا توجد تخصصات مطابقة." : "No matching roles.")}</p>`}
      </div>
    </div>
    <div class="vn-card">
      <strong style="font-family:var(--font-display)">${esc(lang === "ar" ? "خريطة مهارات VN" : "VN Skill Map")}</strong>
      ${Object.keys(CATEGORIES).map((cat) => {
        const count = snap.profiles.filter((p) => p.category === cat).length;
        const pct = Math.max(6, Math.round((count / maxCount) * 100));
        return `
          <div class="skill-bar" data-cat="${esc(cat)}">
            <div style="display:flex;justify-content:space-between;font-size:0.82rem"><span>${esc(cat)}</span><span style="color:var(--vn-gray)">${count}</span></div>
            <div class="skill-bar__track"><div class="skill-bar__fill" style="width:${pct}%"></div></div>
          </div>
        `;
      }).join("")}
    </div>
    <div class="grid-2">
      ${profiles.map((p) => `
        <article class="vn-card">
          <div class="post-head">
            <div class="avatar ${p.verificationLevel !== "none" ? "avatar--verified" : ""}">${esc(initials(p.fullName))}</div>
            <div style="flex:1">
              <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap"><strong>${esc(p.fullName)}</strong>${badgeHtml(p.verificationLevel)}</div>
              <div style="color:var(--vn-red);font-size:0.82rem;font-weight:700">${esc(p.specialization)}</div>
              <div style="color:var(--vn-gray);font-size:0.76rem">${esc(p.country)}</div>
            </div>
            <span class="tag ${p.availability === "available" ? "tag--emerald" : ""}">${esc(p.availability)}</span>
          </div>
          <p style="color:var(--vn-gray);font-size:0.88rem">${esc(p.bio)}</p>
          <div class="chip-row">${(p.skills || []).map((s) => `<span class="tag">${esc(s)}</span>`).join("")}</div>
          <div class="post-actions">
            <button type="button" class="btn btn--primary btn--sm" data-msg-peer="${esc(p.userId)}">${esc(t("message"))}</button>
            <button type="button" class="btn btn--ghost btn--sm" data-share="${esc(`${VN_OFFICIAL_DOMAIN}/#/u/${p.username}`)}">${esc(t("share"))}</button>
          </div>
        </article>
      `).join("")}
    </div>
  `;
}

function renderPortfolio() {
  const filtered = snap.projects.filter((p) => matchesPortfolioCategory(p, portfolioFilter));
  return `
    <div class="section-head">
      <div><h2>${esc(t("navPortfolio"))}</h2><p>${filtered.length}/${snap.projects.length} ${esc(lang === "ar" ? "مشروعاً" : "case studies")}</p></div>
      <button type="button" class="btn btn--primary" id="newProjectBtn">${esc(t("addProject"))}</button>
    </div>
    <div class="chip-row">
      ${PORTFOLIO_FILTERS.map((cat) => {
        const count = snap.projects.filter((p) => matchesPortfolioCategory(p, cat)).length;
        const label = cat === "All" && lang === "ar" ? `${t("all")} (${count})` : `${cat} (${count})`;
        return `<button type="button" class="chip ${portfolioFilter === cat ? "is-active" : ""}" data-proj-filter="${esc(cat)}">${esc(label)}</button>`;
      }).join("")}
    </div>
    <div class="grid-2">
      ${filtered.length ? filtered.map((p) => `
        <article class="vn-card" style="padding:0;overflow:hidden">
          <img src="${IMAGE_MAP[p.imageKey] || IMAGE_MAP.branding}" alt="${esc(p.title)}" style="width:100%;height:200px;object-fit:cover" />
          <div style="padding:16px;display:flex;flex-direction:column;gap:10px">
            <div style="display:flex;justify-content:space-between;align-items:center">
              <span class="tag tag--red">${esc(p.category)}</span>
              ${p.featured ? `<span class="tag tag--gold">SPOTLIGHT</span>` : ""}
            </div>
            <h3 style="font-family:var(--font-display)">${esc(p.title)}</h3>
            <p style="color:var(--vn-gray);font-size:0.88rem">${esc(p.description)}</p>
            <div class="chip-row">${(p.tools || []).map((tool) => `<span class="tag">${esc(tool)}</span>`).join("")}</div>
            <button type="button" class="btn btn--ghost btn--sm" data-share="${esc(`${VN_OFFICIAL_DOMAIN}/#/project/${p.slug}`)}">↗ /project/${esc(p.slug)}</button>
          </div>
        </article>
      `).join("") : `
        <div class="vn-card" style="grid-column:1/-1;text-align:center;padding:32px">
          <p style="color:var(--vn-gray)">${esc(lang === "ar" ? `لا توجد مشاريع في فئة ${portfolioFilter} حالياً.` : `No ${portfolioFilter} projects published yet.`)}</p>
          <div><button type="button" class="btn btn--ghost btn--sm" id="resetProjFilter">${esc(lang === "ar" ? "عرض الكل" : "Show all projects")}</button></div>
        </div>
      `}
    </div>
  `;
}

function renderJobs() {
  const appliedIds = new Set((snap.jobApps || []).map((a) => a.jobId));
  return `
    <div class="section-head">
      <div><h2>${esc(t("navJobs"))}</h2><p>${snap.jobs.length} ${esc(lang === "ar" ? "فرصة متاحة" : "open opportunities")}</p></div>
      <button type="button" class="btn btn--primary" id="newJobBtn">${esc(t("postJob"))}</button>
    </div>
    <div class="grid-2">
      ${snap.jobs.map((j) => `
        <article class="vn-card">
          <div style="display:flex;justify-content:space-between;gap:8px;align-items:flex-start">
            <div>
              <span class="tag tag--red">${esc(j.workMode.toUpperCase())}</span>
              <h3 style="font-family:var(--font-display);margin-top:6px">${esc(j.title)}</h3>
              <div style="color:var(--vn-gray);font-size:0.86rem">${esc(j.companyName)} • ${esc(j.country)}</div>
            </div>
            <span class="tag">${esc(j.compensationRange || j.status)}</span>
          </div>
          <p style="color:var(--vn-gray);font-size:0.88rem">${esc(j.description)}</p>
          <div class="chip-row">${(j.requiredSkills || []).map((s) => `<span class="tag">${esc(s)}</span>`).join("")}</div>
          <div class="post-actions">
            ${appliedIds.has(j.id)
              ? `<span class="tag tag--emerald">✓ ${esc(t("applied"))}</span>`
              : `<button type="button" class="btn btn--primary btn--sm" data-apply-job="${esc(j.id)}">${esc(t("apply"))}</button>`}
          </div>
        </article>
      `).join("")}
    </div>
  `;
}

function renderMessages() {
  const convs = snap.conversations || [];
  if (!convs.find((c) => c.id === activeConvId) && convs[0]) activeConvId = convs[0].id;
  const uid = snap.mode === "cloud" && snap.user ? snap.user.uid : snap.profile.userId;

  return `
    <div class="section-head"><h2>${esc(t("navMessages"))}</h2></div>
    <div class="vn-card chat-layout">
      <div class="chat-list">
        ${convs.length ? convs.map((c) => `
          <button type="button" class="chat-item ${c.id === activeConvId ? "is-active" : ""}" data-conv="${esc(c.id)}">
            <strong>${esc(c.peerTitle)}</strong>
            <span>${esc(c.lastMessage)}</span>
          </button>
        `).join("") : `<p style="color:var(--vn-gray)">No conversations yet.</p>`}
      </div>
      <div class="chat-thread">
        <div class="chat-messages" id="chatMessages">
          ${activeMessages.map((m) => `
            <div class="bubble ${m.senderId === uid ? "bubble--me" : "bubble--them"}">
              <div style="font-size:0.7rem;opacity:0.75;margin-bottom:2px">${esc(m.senderName)}</div>
              ${esc(m.text)}
            </div>
          `).join("")}
        </div>
        <form class="chat-compose" id="chatForm">
          <input class="input" id="chatInput" placeholder="${esc(lang === "ar" ? "اكتب رسالة احترافية..." : "Write a professional message...")}" required />
          <button type="submit" class="btn btn--primary">${esc(lang === "ar" ? "إرسال" : "Send")}</button>
        </form>
      </div>
    </div>
  `;
}

function renderNotifications() {
  const perm = getNotifPermission();
  return `
    <div class="section-head">
      <div><h2>${esc(t("navNotifications"))}</h2><p>${snap.notifications.length} ${esc(lang === "ar" ? "إشعار" : "items")}</p></div>
    </div>
    <div class="vn-card ${perm === "granted" ? "" : "vn-card--accent"}">
      <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:12px">
        <div>
          <strong>${esc(perm === "granted" ? t("notifEnabled") : t("notifBannerTitle"))}</strong>
          <div style="font-size:0.84rem;color:var(--vn-gray)">${esc(t("notifBannerBody"))}</div>
        </div>
        <div style="display:flex;gap:8px">
          ${perm === "granted"
            ? `<button type="button" class="btn btn--ghost btn--sm" id="testNotifBtn">${esc(t("notifTest"))}</button>`
            : `<button type="button" class="btn btn--primary btn--sm" id="enableNotifBtn">${esc(t("notifEnable"))}</button>`}
        </div>
      </div>
    </div>
    ${snap.notifications.map((n) => `
      <div class="vn-card ${!n.read ? "vn-card--accent" : ""}" style="cursor:pointer" data-read-notif="${esc(n.id)}">
        <div style="display:flex;justify-content:space-between;gap:10px;align-items:center">
          <strong>${esc(n.title)}</strong>
          ${!n.read ? `<span class="tag tag--red">${esc(lang === "ar" ? "جديد" : "NEW")}</span>` : ""}
        </div>
        <p style="color:var(--vn-gray);font-size:0.88rem">${esc(n.body)}</p>
      </div>
    `).join("")}
  `;
}

function renderProfile() {
  const p = snap.profile;
  return `
    <div class="hero-card">
      <img src="${IMAGE_MAP.cover}" alt="Cover" class="hero-card__img" style="height:170px" />
      <div class="hero-card__overlay">
        <div style="display:flex;align-items:center;gap:14px">
          <div class="avatar avatar--verified" style="width:62px;height:62px;font-size:1.1rem">${esc(initials(p.fullName))}</div>
          <div>
            <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap">
              <strong style="font-size:1.25rem">${esc(p.fullName)}</strong>
              ${badgeHtml(p.verificationLevel)}
            </div>
            <div style="color:var(--vn-red);font-size:0.86rem;font-weight:700">${esc(p.specialization)}</div>
            <div style="color:var(--vn-gray);font-size:0.8rem" dir="ltr">${esc(VN_OFFICIAL_DOMAIN)}/u/${esc(p.username)}</div>
          </div>
        </div>
      </div>
    </div>
    <div class="vn-card">
      <p style="color:var(--vn-gray)">${esc(p.bio)}</p>
      <div class="chip-row">${(p.skills || []).map((s) => `<span class="tag">${esc(s)}</span>`).join("")}</div>
      <div class="post-actions">
        <button type="button" class="btn btn--primary btn--sm" id="editProfileBtn">${esc(lang === "ar" ? "تعديل الملف" : "Edit Profile")}</button>
        <button type="button" class="btn btn--ghost btn--sm" id="joinTeamBtn">${esc(lang === "ar" ? "انضم لفريق VN" : "Join VN Team")}</button>
        <button type="button" class="btn btn--ghost btn--sm" id="reqVerifyBtn">${esc(lang === "ar" ? "طلب التوثيق" : "Request Verification")}</button>
      </div>
    </div>
    ${snap.teamApps.length ? `
      <div class="vn-card">
        <strong>${esc(lang === "ar" ? "طلبات الانضمام لفريق VN" : "VN Team Applications")}</strong>
        ${snap.teamApps.map((a) => `<div class="tier-row"><strong>${esc(a.specialization)}</strong><span class="tag tag--gold">${esc(a.status)}</span></div>`).join("")}
      </div>` : ""}
    ${snap.verificationReqs.length ? `
      <div class="vn-card">
        <strong>${esc(lang === "ar" ? "طلبات التوثيق" : "Verification Requests")}</strong>
        ${snap.verificationReqs.map((r) => `<div class="tier-row"><strong>${esc(r.requestedLevel)}</strong><span class="tag tag--blue">${esc(r.status)}</span></div>`).join("")}
      </div>` : ""}
  `;
}

function renderSettings() {
  const perm = getNotifPermission();
  return `
    <div class="section-head">
      <div><h2>${esc(t("settingsTitle"))}</h2><p dir="ltr">${esc(VN_OFFICIAL_DOMAIN)}</p></div>
    </div>

    <div class="vn-card">
      <strong>${esc(lang === "ar" ? "حسابك والمزامنة مع التطبيق" : "Account & Android App Sync")}</strong>
      <p style="color:var(--vn-gray);font-size:0.88rem">
        ${snap.mode === "cloud"
          ? esc(lang === "ar" ? `متصل بحساب Google (${snap.user?.email}) — بياناتك متزامنة فوراً مع تطبيق الأندرويد.` : `Signed in as ${snap.user?.email} — synced live with the Android app Firestore database.`)
          : esc(lang === "ar" ? "سجّل الدخول بحساب Google للربط المباشر مع نفس قاعدة بيانات تطبيق الأندرويد." : "Sign in with Google to sync directly with the exact same Cloud Firestore database as the Android app.")}
      </p>
      <div style="display:flex;flex-wrap:wrap;gap:10px">
        ${snap.mode === "cloud"
          ? `<button type="button" class="btn btn--ghost" id="signOutBtn">${esc(t("signOut"))}</button>`
          : `<button type="button" class="btn btn--primary" id="signInGoogleBtn">${esc(t("signInGoogle"))}</button>`}
      </div>
    </div>

    <div class="vn-card">
      <strong>${esc(lang === "ar" ? "الإشعارات الفورية للموقع والتطبيق" : "Browser & App Push Notifications")}</strong>
      <p style="color:var(--vn-gray);font-size:0.86rem">
        ${perm === "granted" ? esc(t("notifEnabled")) : perm === "denied" ? esc(t("notifDenied")) : esc(t("notifBannerBody"))}
      </p>
      <div style="display:flex;gap:10px;flex-wrap:wrap">
        ${perm === "granted"
          ? `<button type="button" class="btn btn--ghost btn--sm" id="testNotifBtn">${esc(t("notifTest"))}</button>`
          : `<button type="button" class="btn btn--primary btn--sm" id="enableNotifBtn">${esc(t("notifEnable"))}</button>`}
      </div>
    </div>

    <div class="vn-card">
      <strong>${esc(lang === "ar" ? "اللغة واتجاه الواجهة وتقليل الحركة" : "Language, Direction & Motion")}</strong>
      <div class="chip-row">
        <button type="button" class="chip ${lang === "en" ? "is-active" : ""}" id="setLangEn">English (LTR)</button>
        <button type="button" class="chip ${lang === "ar" ? "is-active" : ""}" id="setLangAr">العربية (RTL)</button>
        <button type="button" class="chip ${reducedMotion ? "is-active" : ""}" id="toggleReducedMotion">
          ${esc(lang === "ar" ? "تقليل الحركة" : "Reduced Motion")}: ${reducedMotion ? "ON" : "OFF"}
        </button>
      </div>
    </div>

    <!-- All platform overview/details live cleanly inside Settings -> About VN Digital -->
    <div class="vn-card vn-card--accent">
      <div style="display:flex;align-items:center;gap:10px">
        <img src="${ASSET_BASE}/brand/vn-logo.png" alt="VN" style="width:36px;height:36px;border-radius:10px" />
        <div>
          <strong style="font-family:var(--font-display);font-size:1.08rem">${esc(t("aboutTitle"))}</strong>
          <div style="font-size:0.78rem;color:var(--vn-red)" dir="ltr">CREATE. CONNECT. INSPIRE.</div>
        </div>
      </div>
      <p style="color:var(--vn-gray);font-size:0.9rem">${esc(t("aboutBody"))}</p>
      <div class="info-grid">
        <div class="stat-tile"><strong>5</strong><span>${esc(lang === "ar" ? "مجالات إبداعية" : "Disciplines")}</span></div>
        <div class="stat-tile"><strong>34</strong><span>${esc(lang === "ar" ? "تخصصاً دقيقاً" : "Specializations")}</span></div>
        <div class="stat-tile"><strong>4</strong><span>${esc(lang === "ar" ? "مستويات توثيق" : "Trust Tiers")}</span></div>
        <div class="stat-tile"><strong>5</strong><span>${esc(lang === "ar" ? "خطوات توظيف" : "Recruitment Steps")}</span></div>
      </div>
      <div class="tier-row"><strong style="color:var(--vn-blue)">Identity Verified</strong><span>${esc(lang === "ar" ? "هوية موثّقة" : "Confirmed real identity")}</span></div>
      <div class="tier-row"><strong style="color:var(--vn-gold)">Professional Verified</strong><span>${esc(lang === "ar" ? "محترف ومُعرض موثّق" : "Verified career & portfolio")}</span></div>
      <div class="tier-row"><strong style="color:var(--vn-red)">VN Official Team</strong><span>${esc(lang === "ar" ? "عضو فريق VN الرسمي" : "Approved official team directory")}</span></div>
      <div class="tier-row"><strong style="color:var(--vn-red)">VN Official Owner</strong><span dir="ltr">${esc(VN_OWNER_EMAIL)}</span></div>
      <div style="display:flex;flex-wrap:wrap;gap:10px;padding-top:6px">
        <a class="btn btn--primary" href="${esc(VN_RELEASES_URL)}" target="_blank" rel="noopener">${esc(lang === "ar" ? "تحميل تطبيق أندرويد APK" : "Download Android APK")}</a>
        <button type="button" class="btn btn--ghost" data-share="${esc(VN_OFFICIAL_DOMAIN)}">${esc(lang === "ar" ? "نسخ الرابط الرسمي" : "Copy Official Link")}</button>
      </div>
      <div style="font-size:0.78rem;color:var(--vn-gray)" dir="ltr">Official Domain: ${esc(VN_OFFICIAL_DOMAIN)} • Owner: ${esc(VN_OWNER_EMAIL)}</div>
    </div>
  `;
}

// --- Render & Bind Events ---
const mainEl = document.getElementById("appMain");

function renderApp() {
  renderChrome();
  const views = {
    feed: renderFeed,
    discovery: renderDiscovery,
    portfolio: renderPortfolio,
    jobs: renderJobs,
    messages: renderMessages,
    notifications: renderNotifications,
    profile: renderProfile,
    settings: renderSettings
  };
  mainEl.innerHTML = (views[route] || renderFeed)();

  // Notification buttons
  document.getElementById("bannerEnableNotif")?.addEventListener("click", requestBrowserNotifications);
  document.getElementById("enableNotifBtn")?.addEventListener("click", requestBrowserNotifications);
  document.getElementById("bannerDismissNotif")?.addEventListener("click", () => {
    notifBannerDismissed = true;
    localStorage.setItem("vn_notif_banner_dismissed", "1");
    renderApp();
  });
  document.getElementById("testNotifBtn")?.addEventListener("click", () => {
    showBrowserAlert("VN DIGITAL", lang === "ar" ? "إشعار تجريبي: الإشعارات تعمل بنجاح على الموقع!" : "Test alert: VN Digital web alerts are working!");
    toast(lang === "ar" ? "تم إرسال الإشعار التجريبي." : "Test notification sent.");
  });

  // Share buttons
  mainEl.querySelectorAll("[data-share]").forEach((btn) =>
    btn.addEventListener("click", async () => {
      const url = btn.dataset.share;
      if (navigator.share) {
        try { await navigator.share({ title: "VN DIGITAL", text: "CREATE. CONNECT. INSPIRE.", url }); return; } catch (_) {}
      }
      await navigator.clipboard?.writeText(url);
      toast(t("copied"));
    })
  );

  // Feed
  document.getElementById("newPostBtn")?.addEventListener("click", () => {
    openModal(`
      <h3 style="font-family:var(--font-display)">${esc(t("newPost"))}</h3>
      <form id="postForm" style="display:flex;flex-direction:column;gap:10px">
        <div class="field"><label>Title</label><input class="input" name="title" required /></div>
        <div class="field"><label>Category</label><select class="select" name="category">${Object.keys(CATEGORIES).map((c) => `<option>${esc(c)}</option>`).join("")}</select></div>
        <div class="field"><label>Body</label><textarea class="textarea" name="body" required></textarea></div>
        <div style="display:flex;gap:8px;justify-content:flex-end">
          <button type="button" class="btn btn--ghost" id="mCancel">${esc(t("cancel"))}</button>
          <button type="submit" class="btn btn--primary">${esc(t("publish"))}</button>
        </div>
      </form>
    `, (box) => {
      box.querySelector("#mCancel").onclick = closeModal;
      box.querySelector("#postForm").onsubmit = async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await bridge.createPost({ title: fd.get("title"), body: fd.get("body"), category: fd.get("category"), postType: "update", imageKey: "" });
          closeModal();
          toast(lang === "ar" ? "تم نشر المنشور." : "Post published.");
        } catch (err) { toast(err.message); }
      };
    });
  });
  mainEl.querySelectorAll("[data-like]").forEach((btn) =>
    btn.addEventListener("click", () => {
      const post = snap.posts.find((p) => p.id === btn.dataset.like);
      if (post) bridge.likePost(post).catch((e) => toast(e.message));
    })
  );

  // Discovery real-time search
  const searchEl = document.getElementById("dirSearchInput");
  if (searchEl) {
    searchEl.addEventListener("input", (e) => {
      dirQuery = e.target.value;
      const pos = e.target.selectionStart;
      renderApp();
      const ref = document.getElementById("dirSearchInput");
      if (ref) { ref.focus(); ref.setSelectionRange(pos, pos); }
    });
  }
  document.getElementById("dirClearBtn")?.addEventListener("click", () => { dirQuery = ""; renderApp(); });
  document.getElementById("resetDirBtn")?.addEventListener("click", () => { dirQuery = ""; dirCategory = "ALL"; renderApp(); });
  mainEl.querySelectorAll("[data-cat]").forEach((el) =>
    el.addEventListener("click", () => { dirCategory = el.dataset.cat; renderApp(); })
  );
  mainEl.querySelectorAll("[data-quick-role]").forEach((el) =>
    el.addEventListener("click", () => {
      dirQuery = dirQuery.toLowerCase() === el.dataset.quickRole.toLowerCase() ? "" : el.dataset.quickRole;
      renderApp();
    })
  );
  mainEl.querySelectorAll("[data-msg-peer]").forEach((el) =>
    el.addEventListener("click", async () => {
      const peer = snap.profiles.find((p) => p.userId === el.dataset.msgPeer);
      if (!peer) return;
      activeConvId = await bridge.startConversation(peer);
      navigate("messages");
      bindActiveMessages();
    })
  );

  // Portfolio filters & add modal
  mainEl.querySelectorAll("[data-proj-filter]").forEach((btn) =>
    btn.addEventListener("click", () => { portfolioFilter = btn.dataset.projFilter; renderApp(); })
  );
  document.getElementById("resetProjFilter")?.addEventListener("click", () => { portfolioFilter = "All"; renderApp(); });

  document.getElementById("newProjectBtn")?.addEventListener("click", () => {
    openModal(`
      <h3 style="font-family:var(--font-display)">${esc(t("addProject"))}</h3>
      <form id="projForm" style="display:flex;flex-direction:column;gap:10px">
        <div class="field"><label>Project Title</label><input class="input" name="title" required /></div>
        <div class="field"><label>Category</label><select class="select" name="category">${PORTFOLIO_FILTERS.slice(1).map((c) => `<option>${esc(c)}</option>`).join("")}</select></div>
        <div class="field"><label>Description</label><textarea class="textarea" name="description" required></textarea></div>
        <div class="field"><label>Tools (comma-separated)</label><input class="input" name="tools" placeholder="Figma, Blender, After Effects" /></div>
        <div style="display:flex;gap:8px;justify-content:flex-end">
          <button type="button" class="btn btn--ghost" id="mCancel">${esc(t("cancel"))}</button>
          <button type="submit" class="btn btn--primary">${esc(t("publish"))}</button>
        </div>
      </form>
    `, (box) => {
      box.querySelector("#mCancel").onclick = closeModal;
      box.querySelector("#projForm").onsubmit = async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        const tools = String(fd.get("tools") || "").split(",").map((s) => s.trim()).filter(Boolean);
        try {
          await bridge.createProject({ title: fd.get("title"), category: fd.get("category"), description: fd.get("description"), tools, skills: tools, imageKey: "branding" });
          closeModal();
          toast(lang === "ar" ? "تمت إضافة المشروع." : "Project added.");
        } catch (err) { toast(err.message); }
      };
    });
  });

  // Jobs
  document.getElementById("newJobBtn")?.addEventListener("click", () => {
    openModal(`
      <h3 style="font-family:var(--font-display)">${esc(t("postJob"))}</h3>
      <form id="jobForm" style="display:flex;flex-direction:column;gap:10px">
        <div class="field"><label>Company</label><input class="input" name="company" required /></div>
        <div class="field"><label>Role Title</label><input class="input" name="title" required /></div>
        <div class="field"><label>Work Mode</label><select class="select" name="mode"><option value="remote">Remote</option><option value="hybrid">Hybrid</option><option value="onsite">On-site</option></select></div>
        <div class="field"><label>Description</label><textarea class="textarea" name="description" required></textarea></div>
        <div style="display:flex;gap:8px;justify-content:flex-end">
          <button type="button" class="btn btn--ghost" id="mCancel">${esc(t("cancel"))}</button>
          <button type="submit" class="btn btn--primary">${esc(t("publish"))}</button>
        </div>
      </form>
    `, (box) => {
      box.querySelector("#mCancel").onclick = closeModal;
      box.querySelector("#jobForm").onsubmit = async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await bridge.createJob({ companyName: fd.get("company"), title: fd.get("title"), specialization: fd.get("title"), description: fd.get("description"), requiredSkills: [], country: "Remote", workMode: fd.get("mode") });
          closeModal();
          toast(lang === "ar" ? "تم نشر الفرصة." : "Opportunity posted.");
        } catch (err) { toast(err.message); }
      };
    });
  });
  mainEl.querySelectorAll("[data-apply-job]").forEach((btn) =>
    btn.addEventListener("click", async () => {
      const job = snap.jobs.find((j) => j.id === btn.dataset.applyJob);
      if (job) {
        await bridge.applyToJob(job, `Interested in ${job.title} — applying via VN Digital.`, `${VN_OFFICIAL_DOMAIN}/u/${snap.profile.username}`);
        toast(lang === "ar" ? "تم إرسال طلب التقديم." : "Application submitted.");
      }
    })
  );

  // Messages
  mainEl.querySelectorAll("[data-conv]").forEach((btn) =>
    btn.addEventListener("click", () => {
      activeConvId = btn.dataset.conv;
      bindActiveMessages();
      renderApp();
    })
  );
  document.getElementById("chatForm")?.addEventListener("submit", async (e) => {
    e.preventDefault();
    const input = document.getElementById("chatInput");
    const text = input.value.trim();
    if (!text) return;
    input.value = "";
    await bridge.sendMessage(activeConvId, text);
    bindActiveMessages();
  });

  // Notifications read
  mainEl.querySelectorAll("[data-read-notif]").forEach((el) =>
    el.addEventListener("click", () => bridge.markNotificationRead(el.dataset.readNotif))
  );

  // Profile modals
  document.getElementById("editProfileBtn")?.addEventListener("click", () => {
    const p = snap.profile;
    openModal(`
      <h3 style="font-family:var(--font-display)">${esc(lang === "ar" ? "تعديل الملف الشخصي" : "Edit Profile")}</h3>
      <form id="profForm" style="display:flex;flex-direction:column;gap:10px">
        <div class="field"><label>Full Name</label><input class="input" name="fullName" value="${esc(p.fullName)}" required /></div>
        <div class="field"><label>Username</label><input class="input" name="username" value="${esc(p.username)}" required /></div>
        <div class="field"><label>Specialization</label><input class="input" name="specialization" value="${esc(p.specialization)}" required /></div>
        <div class="field"><label>Country</label><select class="select" name="country">${COUNTRIES.map((c) => `<option ${c === p.country ? "selected" : ""}>${esc(c)}</option>`).join("")}</select></div>
        <div class="field"><label>Bio</label><textarea class="textarea" name="bio">${esc(p.bio)}</textarea></div>
        <div style="display:flex;gap:8px;justify-content:flex-end">
          <button type="button" class="btn btn--ghost" id="mCancel">${esc(t("cancel"))}</button>
          <button type="submit" class="btn btn--primary">${esc(t("save"))}</button>
        </div>
      </form>
    `, (box) => {
      box.querySelector("#mCancel").onclick = closeModal;
      box.querySelector("#profForm").onsubmit = async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        await bridge.updateProfile({
          fullName: fd.get("fullName"), username: fd.get("username"),
          specialization: fd.get("specialization"), country: fd.get("country"), bio: fd.get("bio")
        });
        closeModal();
        toast(lang === "ar" ? "تم تحديث الملف." : "Profile updated.");
      };
    });
  });

  document.getElementById("joinTeamBtn")?.addEventListener("click", () => {
    openModal(`
      <h3 style="font-family:var(--font-display)">${esc(lang === "ar" ? "انضم لفريق VN الرسمي" : "Join VN Team")}</h3>
      <form id="teamForm" style="display:flex;flex-direction:column;gap:10px">
        <div class="field"><label>Specialization</label><select class="select" name="spec">${ALL_ROLES.map((r) => `<option>${esc(r.role)}</option>`).join("")}</select></div>
        <div class="field"><label>Years of Experience</label><input class="input" type="number" name="years" value="3" min="0" max="60" /></div>
        <div class="field"><label>Portfolio URL</label><input class="input" name="url" placeholder="https://..." required /></div>
        <div class="field"><label>Application Note</label><textarea class="textarea" name="msg" minlength="10" required></textarea></div>
        <div style="display:flex;gap:8px;justify-content:flex-end">
          <button type="button" class="btn btn--ghost" id="mCancel">${esc(t("cancel"))}</button>
          <button type="submit" class="btn btn--primary">${esc(t("publish"))}</button>
        </div>
      </form>
    `, (box) => {
      box.querySelector("#mCancel").onclick = closeModal;
      box.querySelector("#teamForm").onsubmit = async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        await bridge.submitTeamApplication({ specialization: fd.get("spec"), experienceYears: fd.get("years"), skills: [], portfolioUrl: fd.get("url"), message: fd.get("msg") });
        closeModal();
        toast(lang === "ar" ? "طلبك قيد المراجعة من فريق VN." : "Your application is being reviewed by the VN team.");
      };
    });
  });

  document.getElementById("reqVerifyBtn")?.addEventListener("click", () => {
    openModal(`
      <h3 style="font-family:var(--font-display)">${esc(lang === "ar" ? "طلب توثيق الحساب" : "Request Verification")}</h3>
      <form id="verifyForm" style="display:flex;flex-direction:column;gap:10px">
        <div class="field"><label>Level</label><select class="select" name="level"><option value="identity">Identity Verified</option><option value="professional">Professional Verified</option><option value="vn_team">VN Official Team</option></select></div>
        <div class="field"><label>Portfolio / Evidence URL</label><input class="input" name="url" placeholder="https://..." required /></div>
        <div class="field"><label>Evidence Summary</label><textarea class="textarea" name="summary" minlength="5" required></textarea></div>
        <div style="display:flex;gap:8px;justify-content:flex-end">
          <button type="button" class="btn btn--ghost" id="mCancel">${esc(t("cancel"))}</button>
          <button type="submit" class="btn btn--primary">${esc(t("publish"))}</button>
        </div>
      </form>
    `, (box) => {
      box.querySelector("#mCancel").onclick = closeModal;
      box.querySelector("#verifyForm").onsubmit = async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        await bridge.submitVerificationRequest({ requestedLevel: fd.get("level"), evidenceSummary: fd.get("summary"), portfolioUrl: fd.get("url") });
        closeModal();
        toast(lang === "ar" ? "تم إرسال طلب التوثيق للمراجعة." : "Verification request submitted.");
      };
    });
  });

  // Settings
  document.getElementById("signInGoogleBtn")?.addEventListener("click", async () => {
    try { await bridge.signInWithGoogle(); toast(lang === "ar" ? "تم تسجيل الدخول بنجاح!" : "Signed in to VN Cloud!"); }
    catch (err) { toast(err.message); }
  });
  document.getElementById("signOutBtn")?.addEventListener("click", async () => {
    await bridge.signOutUser();
    toast(lang === "ar" ? "تم تسجيل الخروج." : "Signed out.");
  });
  document.getElementById("setLangEn")?.addEventListener("click", () => { lang = "en"; localStorage.setItem("vn_lang", "en"); renderApp(); });
  document.getElementById("setLangAr")?.addEventListener("click", () => { lang = "ar"; localStorage.setItem("vn_lang", "ar"); renderApp(); });
  document.getElementById("toggleReducedMotion")?.addEventListener("click", () => {
    reducedMotion = !reducedMotion;
    localStorage.setItem("vn_reduced_motion", reducedMotion ? "1" : "0");
    renderApp();
  });
}

function bindActiveMessages() {
  if (msgUnsub) { try { msgUnsub(); } catch (_) {} }
  msgUnsub = bridge.subscribeMessages(activeConvId, (msgs) => {
    activeMessages = msgs;
    if (route === "messages") {
      const box = document.getElementById("chatMessages");
      if (box) {
        const uid = snap.mode === "cloud" && snap.user ? snap.user.uid : snap.profile.userId;
        box.innerHTML = activeMessages.map((m) => `
          <div class="bubble ${m.senderId === uid ? "bubble--me" : "bubble--them"}">
            <div style="font-size:0.7rem;opacity:0.75;margin-bottom:2px">${esc(m.senderName)}</div>
            ${esc(m.text)}
          </div>
        `).join("");
        box.scrollTop = box.scrollHeight;
      }
    }
  });
}

// Topbar static actions
document.getElementById("brandHomeBtn")?.addEventListener("click", () => navigate("feed"));
document.getElementById("searchShortcutBtn")?.addEventListener("click", () => navigate("discovery"));
document.getElementById("bellBtn")?.addEventListener("click", () => navigate("notifications"));
document.getElementById("avatarBtn")?.addEventListener("click", () => navigate("profile"));
document.getElementById("langToggleBtn")?.addEventListener("click", () => {
  lang = lang === "en" ? "ar" : "en";
  localStorage.setItem("vn_lang", lang);
  renderApp();
});

// Boot unified Firebase + Local bridge
bridge.init(
  (nextSnap) => {
    snap = nextSnap;
    renderApp();
  },
  (notif) => {
    showBrowserAlert(notif.title, notif.body);
    toast(`${notif.title}: ${notif.body}`);
  }
);
bindActiveMessages();
renderApp();
