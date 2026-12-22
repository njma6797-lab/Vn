export const CATEGORIES = {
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

export const ALL_ROLES = Object.entries(CATEGORIES).flatMap(([category, roles]) =>
  roles.map((role) => ({ category, role }))
);

export const COUNTRIES = [
  "United Kingdom", "United Arab Emirates", "United States", "Saudi Arabia",
  "Germany", "France", "Netherlands", "Canada", "Japan", "Singapore",
  "Spain", "Italy", "Egypt", "Jordan", "Qatar", "Kuwait",
  "Australia", "Switzerland", "Sweden"
];

export const QUICK_ROLES = [
  "Creative Director", "UI/UX Designer", "Performance Marketer",
  "Photographer", "Video Editor", "Brand Identity Designer"
];

export const STARTER_PROFILES = [
  {
    id: "vn_dir_1",
    userId: "vn_dir_1",
    fullName: "Elena Vance",
    username: "elenavance",
    headline: "Global Creative Director • Luxury & Technology Campaigns",
    bio: "Leading international launch systems across London, Milan, and Tokyo for design-driven brands.",
    category: "Creative Advertising",
    specialization: "Creative Director",
    skills: ["Art Direction", "Brand Strategy", "Campaigns", "Film Direction"],
    country: "United Kingdom",
    availability: "available",
    verificationLevel: "vn_team",
    portfolioCount: 14,
    followersCount: 0
  },
  {
    id: "vn_dir_2",
    userId: "vn_dir_2",
    fullName: "Tariq Al-Mansoor",
    username: "tariqmedia",
    headline: "Performance Marketer & Growth Lead",
    bio: "Scaling full-funnel paid acquisition and creative testing frameworks across EMEA and North America.",
    category: "Digital Marketing",
    specialization: "Performance Marketer",
    skills: ["Media Buying", "Creative Testing", "Analytics", "SEO"],
    country: "United Arab Emirates",
    availability: "open_to_offers",
    verificationLevel: "professional",
    portfolioCount: 9,
    followersCount: 0
  },
  {
    id: "vn_dir_3",
    userId: "vn_dir_3",
    fullName: "Hana Takahashi",
    username: "hanamotion",
    headline: "3D & Motion Designer • Spatial Brand Systems",
    bio: "Crafting tactile kinetic typography, glass shader systems, and launch films for global software studios.",
    category: "Design",
    specialization: "3D Designer",
    skills: ["Cinema 4D", "Octane", "Motion Design", "Figma"],
    country: "Japan",
    availability: "available",
    verificationLevel: "identity",
    portfolioCount: 11,
    followersCount: 0
  },
  {
    id: "vn_dir_4",
    userId: "vn_dir_4",
    fullName: "Lucas Meyer",
    username: "lucasmeyer",
    headline: "Commercial & Product Photographer",
    bio: "High-contrast studio lighting, architectural shadows, and editorial luxury product campaigns.",
    category: "Photography",
    specialization: "Commercial Photographer",
    skills: ["Studio Lighting", "Product Photography", "Retouching", "Color Grading"],
    country: "Germany",
    availability: "booked",
    verificationLevel: "professional",
    portfolioCount: 18,
    followersCount: 0
  }
];

export const STARTER_POSTS = [
  {
    id: "post_spot_1",
    authorId: "vn_dir_1",
    authorName: "Elena Vance",
    authorUsername: "elenavance",
    authorHeadline: "Global Creative Director",
    authorVerification: "vn_team",
    category: "Creative Advertising",
    postType: "case_study",
    title: "Architectural Restraint in Luxury Digital Launch Films",
    body: "Minimal obsidian framing, single-source crimson rim lighting, and disciplined negative space cut viewer drop-off and lifted brand recall across three markets.",
    imageKey: "cover",
    likesCount: 0,
    commentsCount: 0
  },
  {
    id: "post_spot_2",
    authorId: "vn_dir_3",
    authorName: "Hana Takahashi",
    authorUsername: "hanamotion",
    authorHeadline: "3D & Motion Designer",
    authorVerification: "identity",
    category: "Design",
    postType: "project",
    title: "Glass Plane Typography — Modular System V2",
    body: "Exploring translucent smoked-glass UI layers paired with crisp hairline vectors for our upcoming product showcase.",
    imageKey: "digital",
    likesCount: 0,
    commentsCount: 0
  }
];

export const STARTER_PROJECTS = [
  {
    id: "proj_1",
    ownerId: "vn_dir_1",
    ownerName: "Elena Vance",
    slug: "obsidian-identity-system",
    title: "Obsidian Identity System",
    category: "Design",
    description: "End-to-end packaging, crimson-edged stationery, and global visual language built for an architectural fragrance house.",
    clientType: "Luxury Retail",
    tools: ["Illustrator", "InDesign", "Blender"],
    skills: ["Brand Identity", "Packaging", "Art Direction"],
    imageKey: "branding",
    visibility: "public",
    featured: true
  },
  {
    id: "proj_2",
    ownerId: "vn_dir_4",
    ownerName: "Lucas Meyer",
    slug: "noir-crimson-campaign",
    title: "Noir & Crimson Studio Series",
    category: "Photography",
    description: "Editorial product campaign captured on 35mm aesthetics with single-tube red architectural lighting.",
    clientType: "Beauty & Fragrance",
    tools: ["Capture One", "Photoshop"],
    skills: ["Commercial Photography", "Lighting", "Retouching"],
    imageKey: "campaign",
    visibility: "public",
    featured: true
  },
  {
    id: "proj_3",
    ownerId: "vn_dir_3",
    ownerName: "Hana Takahashi",
    slug: "spatial-grid-motion",
    title: "Spatial Grid Motion Language",
    category: "Video & Content",
    description: "3D kinetic system developed for keynote reveals and interactive product trailers.",
    clientType: "Consumer Technology",
    tools: ["Cinema 4D", "After Effects", "Figma"],
    skills: ["Motion Design", "3D Rendering", "UI Systems"],
    imageKey: "digital",
    visibility: "public",
    featured: false
  }
];

export const STARTER_JOBS = [
  {
    id: "job_1",
    posterId: "vn_dir_1",
    companyName: "VN Digital Studio",
    title: "Senior Brand Identity Designer",
    specialization: "Brand Identity Designer",
    description: "Lead international visual identity systems, typography direction, and pitch decks for luxury and tech partners.",
    requiredSkills: ["Brand Identity", "Typography", "Figma", "Art Direction"],
    country: "Remote",
    workMode: "remote",
    compensationRange: "Contract • Competitive",
    status: "open"
  },
  {
    id: "job_2",
    posterId: "vn_dir_2",
    companyName: "Northstar Media Group",
    title: "Performance Creative Strategist",
    specialization: "Creative Strategist",
    description: "Bridge paid acquisition insights with high-converting short-form ad concepts across European and MENA launches.",
    requiredSkills: ["Creative Strategy", "Media Buying", "Copywriting"],
    country: "United Arab Emirates",
    workMode: "hybrid",
    compensationRange: "Full-time",
    status: "open"
  }
];

export const DICT = {
  en: {
    langToggle: "العربية",
    navFeed: "Feed",
    navDiscovery: "Directory",
    navPortfolio: "Portfolio",
    navJobs: "Jobs",
    navMessages: "Messages",
    navNotifications: "Alerts",
    navProfile: "Profile",
    navSettings: "Settings",
    navOwner: "Owner",
    signInGoogle: "Sign in with Google",
    signOut: "Sign Out",
    syncLive: "Cloud Live",
    syncLocal: "Local Mode",
    notifBannerTitle: "Stay synced with VN Digital alerts",
    notifBannerBody: "Enable browser notifications to receive messages, job updates, and verification decisions instantly.",
    notifEnable: "Enable Alerts",
    notifLater: "Later",
    notifTest: "Send Test Alert",
    notifEnabled: "Notifications Active",
    notifDenied: "Blocked in browser settings",
    newPost: "New Post",
    addProject: "Add Project",
    postJob: "Post Opportunity",
    searchHint: "Search roles, specializations, skills, talent...",
    all: "All",
    reset: "Reset",
    like: "Like",
    comment: "Comments",
    share: "Share",
    apply: "Apply",
    applied: "Applied",
    message: "Message",
    viewProfile: "View Profile",
    save: "Save Changes",
    cancel: "Cancel",
    publish: "Publish",
    copied: "Link copied to clipboard!",
    settingsTitle: "Settings & Platform Info",
    aboutTitle: "About VN Digital",
    aboutSubtitle: "The Global Network for Creative Professionals.",
    aboutBody: "An international creative ecosystem uniting networking, curated portfolios, talent discovery, 5-step team recruitment, and 4 server-verified trust tiers — synchronized directly with the VN Digital Android app via Cloud Firestore."
  },
  ar: {
    langToggle: "English",
    navFeed: "الشبكة",
    navDiscovery: "المواهب والدليل",
    navPortfolio: "المعرض",
    navJobs: "الوظائف",
    navMessages: "الرسائل",
    navNotifications: "الإشعارات",
    navProfile: "الملف الشخصي",
    navSettings: "الإعدادات",
    navOwner: "لوحة المالك",
    signInGoogle: "دخول بحساب Google",
    signOut: "تسجيل الخروج",
    syncLive: "متصل بالسحابة",
    syncLocal: "الوضع المحلي",
    notifBannerTitle: "فعّل إشعارات VN Digital الفورية",
    notifBannerBody: "استقبل تنبيهات الرسائل وتحديثات الوظائف وقرارات التوثيق لحظة وصولها على الويب والتطبيق.",
    notifEnable: "تفعيل الإشعارات",
    notifLater: "لاحقاً",
    notifTest: "إرسال إشعار تجريبي",
    notifEnabled: "الإشعارات مفعّلة",
    notifDenied: "محظورة من إعدادات المتصفح",
    newPost: "منشور جديد",
    addProject: "إضافة مشروع",
    postJob: "نشر فرصة",
    searchHint: "ابحث فوراً عن تخصص أو دور إبداعي أو موهبة...",
    all: "الكل",
    reset: "إعادة ضبط",
    like: "إعجاب",
    comment: "تعليقات",
    share: "مشاركة",
    apply: "تقديم",
    applied: "تم التقديم",
    message: "مراسلة",
    viewProfile: "عرض الملف",
    save: "حفظ التغييرات",
    cancel: "إلغاء",
    publish: "نشر",
    copied: "تم نسخ الرابط بنجاح!",
    settingsTitle: "الإعدادات ومعلومات المنصة",
    aboutTitle: "حول منصة VN Digital",
    aboutSubtitle: "الشبكة العالمية للمحترفين المبدعين.",
    aboutBody: "منظومة دولية متكاملة تجمع التواصل المهني، معارض الأعمال، اكتشاف المواهب، التوظيف الرسمي (5 خطوات)، و4 مستويات توثيق محمية — مرتبطة بشكل مباشر مع تطبيق أندرويد VN Digital عبر سحابة واحدة."
  }
};
