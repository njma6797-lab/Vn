const OFFICIAL_URL = "https://vndigital.duckdns.org";

const CATEGORIES = {
  "Digital Marketing": [
    "Digital Marketing Specialist", "Social Media Manager", "Media Buyer",
    "Performance Marketer", "SEO Specialist", "Marketing Strategist",
    "Growth Marketer", "Marketing Analyst"
  ],
  "Creative Advertising": [
    "Creative Director", "Advertising Specialist", "Creative Strategist",
    "Campaign Manager", "Art Director", "Copywriter", "Brand Strategist"
  ],
  "Design": [
    "Graphic Designer", "UI/UX Designer", "Web Designer",
    "Motion Designer", "Brand Identity Designer", "Illustrator", "3D Designer"
  ],
  "Photography": [
    "Photographer", "Product Photographer", "Fashion Photographer",
    "Commercial Photographer", "Photo Editor", "Retoucher"
  ],
  "Video & Content": [
    "Video Editor", "Videographer", "Content Creator",
    "Video Producer", "Creative Producer", "Scriptwriter"
  ]
};

const ALL_ROLES = Object.entries(CATEGORIES).flatMap(([category, roles]) =>
  roles.map((role) => ({ category, role }))
);

const DICT = {
  en: {
    navDirectory: "Directory",
    navPortfolio: "Portfolio",
    navRecruitment: "Join VN Team",
    navSecurity: "Trust",
    navApp: "Android App",
    share: "Share",
    heroTitle: "The Global Network for Creative Professionals.",
    heroSubtitle: "An international creative ecosystem combining professional networking, curated portfolios, talent discovery, recruitment, verified identities, and global brand opportunities.",
    ctaDownload: "Download Android APK",
    ctaExplore: "Explore Disciplines",
    statCategories: "Creative Disciplines",
    statRoles: "Specializations",
    statTiers: "Verification Tiers",
    statLang: "Full LTR & RTL",
    kickerDirectory: "TALENT DIRECTORY",
    dirTitle: "Five Global Creative Pillars",
    dirSubtitle: "Filter specializations across marketing, advertising, design, photography, and media production.",
    searchPlaceholder: "Search roles, disciplines, or specializations...",
    allCategories: "All",
    emptySearch: "No creative roles matched your search.",
    resetFilters: "Reset Filters",
    kickerSpotlight: "VN CREATIVE SPOTLIGHT",
    spotTitle: "Curated Global Case Studies",
    proj1Desc: "Architectural stationery, crimson foil edges, and packaging system for an international luxury fragrance house.",
    proj2Desc: "High-contrast editorial studio photography illuminated with a single crimson architectural tube.",
    proj3Desc: "Layered smoked-glass 3D motion system crafted for international tech product launches.",
    kickerRecruit: "VN TEAM RECRUITMENT",
    recruitTitle: "Join the Official VN Team",
    recruitSubtitle: "Applications are strictly reviewed inside the Owner Control Center. Roles are never auto-assigned.",
    step1: "Select primary creative specialization",
    step2: "Add verified experience and core skills",
    step3: "Submit portfolio case study links",
    step4: "Write your executive application note",
    step5: "Owner review, interview & badge activation",
    kickerTrust: "VERIFICATION & SECURITY",
    trustTitle: "Auditable Zero-Trust Governance",
    trustSubtitle: "Every badge, role, and administrative action is enforced server-side with isolated PII storage and audit logs.",
    kickerApp: "ANDROID ECOSYSTEM",
    appTitle: "Built with Kotlin, Jetpack Compose & Safe Firebase Architecture",
    appSubtitle: "Automated GitHub Actions builds signed Debug APKs directly to Artifacts & Releases using JDK 21 and Gradle 9.3.1 — runs seamlessly with or without google-services.json.",
    openReleases: "Open GitHub Releases",
    copyLink: "Copy Official Link",
    copied: "Official VN Digital link copied!",
    langBtn: "العربية"
  },
  ar: {
    navDirectory: "التخصصات",
    navPortfolio: "الأعمال",
    navRecruitment: "انضم للفريق",
    navSecurity: "الأمان",
    navApp: "تطبيق أندرويد",
    share: "مشاركة",
    heroTitle: "الشبكة العالمية للمحترفين المبدعين.",
    heroSubtitle: "منظومة دولية تجمع التواصل المهني، معارض الأعمال الإبداعية، اكتشاف المواهب، التوظيف الرسمي، التوثيق المعتمد، والفرص العالمية.",
    ctaDownload: "تحميل APK للأندرويد",
    ctaExplore: "استكشاف التخصصات",
    statCategories: "مجالات إبداعية",
    statRoles: "تخصصاً دقيقاً",
    statTiers: "مستويات توثيق",
    statLang: "دعم كامل للعربية",
    kickerDirectory: "دليل المواهب",
    dirTitle: "خمس ركائز إبداعية عالمية",
    dirSubtitle: "تصفّح وابحث فورياً في التخصصات الدقيقة للتسويق الرقمي والإعلان والتصميم والتصوير وصناعة المحتوى.",
    searchPlaceholder: "ابحث فورياً عن دور أو تخصص إبداعي...",
    allCategories: "الكل",
    emptySearch: "لا توجد تخصصات مطابقة لبحثك حالياً.",
    resetFilters: "إعادة ضبط الفلاتر",
    kickerSpotlight: "إضاءة VN الإبداعية",
    spotTitle: "دراسات حالة عالمية مختارة",
    proj1Desc: "نظام هوية بصرية فاخر ببطاقات داكنة وحواف قرمزية وتغليف معماري لدار عطور دولية.",
    proj2Desc: "تصوير استوديو تحريري عالي التباين بإضاءة أنبوب قرمزي أحادي.",
    proj3Desc: "لغة حركة ثلاثية الأبعاد بطبقات زجاج مدخّن لإطلاقات المنتجات التقنية العالمية.",
    kickerRecruit: "توظيف فريق VN",
    recruitTitle: "انضم إلى فريق VN الرسمي",
    recruitSubtitle: "تُراجع الطلبات حصرياً داخل مركز تحكم المالك — لا يتم منح العضوية تلقائياً.",
    step1: "اختر تخصصك الإبداعي الأساسي",
    step2: "أضف سنوات الخبرة والمهارات الأساسية",
    step3: "أرفق روابط معرض أعمالك",
    step4: "اكتب رسالة التقديم التنفيذية",
    step5: "مراجعة المالك والمقابلة وتفعيل الشارة",
    kickerTrust: "التوثيق والحماية",
    trustTitle: "حوكمة أمنية قابلة للتدقيق",
    trustSubtitle: "كل شارة وصلاحية تُدار عبر تحقق خادمي مع عزل تام للبيانات الشخصية وسجل تدقيق.",
    kickerApp: "تطبيق أندرويد",
    appTitle: "مبني بـ Kotlin وJetpack Compose وبنية Firebase الآمنة",
    appSubtitle: "يبني GitHub Actions ملف الـ APK تلقائياً إلى Artifacts وReleases بـ JDK 21 وGradle 9.3.1 — ويعمل بأمان حتى بدون google-services.json.",
    openReleases: "فتح إصدارات GitHub",
    copyLink: "نسخ الرابط الرسمي",
    copied: "تم نسخ رابط VN Digital الرسمي!",
    langBtn: "English"
  }
};

let currentLang = "en";
let activeCategory = "ALL";
let searchQuery = "";

const toastEl = document.getElementById("toast");
function showToast(msg) {
  toastEl.textContent = msg;
  toastEl.classList.add("is-show");
  setTimeout(() => toastEl.classList.remove("is-show"), 2600);
}

function escapeHtml(text) {
  return text
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function highlightMatch(text, query) {
  const safeText = escapeHtml(text);
  const q = query.trim();
  if (!q) return safeText;
  const escapedQuery = q.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  return safeText.replace(new RegExp(`(${escapedQuery})`, "gi"), "<mark>$1</mark>");
}

// Splash sequence
const splash = document.getElementById("splash");
const hideSplash = () => splash?.classList.add("is-hidden");
document.getElementById("skipSplash")?.addEventListener("click", hideSplash);
const prefersReduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
setTimeout(hideSplash, prefersReduced ? 450 : 1900);

// Directory elements
const searchInput = document.getElementById("directorySearch");
const clearSearchBtn = document.getElementById("clearSearchBtn");
const metaEl = document.getElementById("directoryMeta");
const tabsEl = document.getElementById("categoryTabs");
const gridEl = document.getElementById("rolesGrid");

function renderDirectory() {
  const q = searchQuery.trim().toLowerCase();
  if (clearSearchBtn) clearSearchBtn.hidden = searchQuery.length === 0;

  // Build tabs with live filtered counts for the current query
  tabsEl.innerHTML = "";
  const allMatches = ALL_ROLES.filter(
    (item) => !q || item.role.toLowerCase().includes(q) || item.category.toLowerCase().includes(q)
  );

  const allTab = document.createElement("button");
  allTab.className = `tab ${activeCategory === "ALL" ? "is-active" : ""}`;
  allTab.type = "button";
  allTab.setAttribute("role", "tab");
  allTab.setAttribute("aria-selected", String(activeCategory === "ALL"));
  allTab.textContent = `${DICT[currentLang].allCategories} (${allMatches.length})`;
  allTab.addEventListener("click", () => {
    activeCategory = "ALL";
    renderDirectory();
  });
  tabsEl.appendChild(allTab);

  Object.keys(CATEGORIES).forEach((cat) => {
    const count = allMatches.filter((item) => item.category === cat).length;
    const btn = document.createElement("button");
    btn.className = `tab ${cat === activeCategory ? "is-active" : ""}`;
    btn.type = "button";
    btn.setAttribute("role", "tab");
    btn.setAttribute("aria-selected", String(cat === activeCategory));
    btn.textContent = `${cat} (${count})`;
    btn.addEventListener("click", () => {
      activeCategory = cat;
      renderDirectory();
    });
    tabsEl.appendChild(btn);
  });

  const visibleRoles = activeCategory === "ALL"
    ? allMatches
    : allMatches.filter((item) => item.category === activeCategory);

  if (metaEl) {
    metaEl.innerHTML = currentLang === "ar"
      ? `عرض <strong>${visibleRoles.length}</strong> من <strong>${ALL_ROLES.length}</strong> تخصصاً`
      : `Showing <strong>${visibleRoles.length}</strong> of <strong>${ALL_ROLES.length}</strong> specializations`;
  }

  gridEl.innerHTML = "";
  if (visibleRoles.length === 0) {
    const empty = document.createElement("div");
    empty.className = "roles-empty";
    empty.innerHTML = `
      <p>${escapeHtml(DICT[currentLang].emptySearch)}</p>
      <button type="button" class="pill-btn pill-btn--accent" id="resetDirBtn">${escapeHtml(DICT[currentLang].resetFilters)}</button>
    `;
    gridEl.appendChild(empty);
    document.getElementById("resetDirBtn")?.addEventListener("click", () => {
      searchQuery = "";
      activeCategory = "ALL";
      if (searchInput) searchInput.value = "";
      renderDirectory();
      searchInput?.focus();
    });
    return;
  }

  visibleRoles.forEach(({ category, role }) => {
    const card = document.createElement("div");
    card.className = "role-card";
    card.innerHTML = `<span>${highlightMatch(category.toUpperCase(), searchQuery)}</span><strong>${highlightMatch(role, searchQuery)}</strong>`;
    gridEl.appendChild(card);
  });
}

// Real-time search listeners
searchInput?.addEventListener("input", (event) => {
  searchQuery = event.target.value;
  renderDirectory();
});
searchInput?.addEventListener("keydown", (event) => {
  if (event.key === "Escape") {
    searchQuery = "";
    searchInput.value = "";
    renderDirectory();
  }
});
clearSearchBtn?.addEventListener("click", () => {
  searchQuery = "";
  if (searchInput) {
    searchInput.value = "";
    searchInput.focus();
  }
  renderDirectory();
});

// Language toggle (LTR / RTL)
function applyLanguage(lang) {
  currentLang = lang;
  const isAr = lang === "ar";
  document.documentElement.lang = lang;
  document.documentElement.dir = isAr ? "rtl" : "ltr";
  document.querySelectorAll("[data-i18n]").forEach((el) => {
    const key = el.getAttribute("data-i18n");
    if (DICT[lang][key]) el.textContent = DICT[lang][key];
  });
  document.querySelectorAll("[data-i18n-placeholder]").forEach((el) => {
    const key = el.getAttribute("data-i18n-placeholder");
    if (DICT[lang][key]) el.setAttribute("placeholder", DICT[lang][key]);
  });
  document.getElementById("langToggle").textContent = DICT[lang].langBtn;
  renderDirectory();
}

document.getElementById("langToggle")?.addEventListener("click", () => {
  applyLanguage(currentLang === "en" ? "ar" : "en");
});

// Share / Copy official link
async function shareOfficial() {
  if (navigator.share) {
    try {
      await navigator.share({
        title: "VN DIGITAL — Global Creative Professional Network",
        text: "CREATE. CONNECT. INSPIRE.",
        url: OFFICIAL_URL
      });
      return;
    } catch (_) {}
  }
  await navigator.clipboard?.writeText(OFFICIAL_URL);
  showToast(DICT[currentLang].copied);
}
document.getElementById("shareBtn")?.addEventListener("click", shareOfficial);
document.getElementById("copyShareCard")?.addEventListener("click", shareOfficial);

// Auto-link GitHub Releases when hosted on *.github.io/<repo>/
if (window.location.hostname.endsWith(".github.io")) {
  const owner = window.location.hostname.replace(".github.io", "");
  const repo = window.location.pathname.split("/").filter(Boolean)[0];
  if (owner && repo) {
    const releaseUrl = `https://github.com/${owner}/${repo}/releases/latest`;
    document.getElementById("releasesLink")?.setAttribute("href", releaseUrl);
    document.getElementById("apkDownloadBtn")?.setAttribute("href", releaseUrl);
  }
}

// Scroll reveal
const observer = new IntersectionObserver(
  (entries) => entries.forEach((e) => e.isIntersecting && e.target.classList.add("is-visible")),
  { threshold: 0.12 }
);
document.querySelectorAll(".reveal").forEach((el) => observer.observe(el));

applyLanguage("en");
