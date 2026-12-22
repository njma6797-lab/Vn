import type { LanguageCode } from '../types/models';

export interface StringPack {
  lang: LanguageCode;
  brandName: string;
  tagline: string;
  slogan: string;
  authSubtitle: string;
  signInWithGoogle: string;
  firebaseConnected: string;
  firebaseNotConnectedTitle: string;
  firebaseNotConnectedBody: string;
  navFeed: string;
  navDirectory: string;
  navPortfolio: string;
  navJobs: string;
  navMessages: string;
  navNotifications: string;
  navProfile: string;
  navRecruitment: string;
  navVerification: string;
  navSettings: string;
  navOwnerCenter: string;
  signOut: string;
  searchHint: string;
  createPost: string;
  publish: string;
  cancel: string;
  save: string;
  apply: string;
  withdraw: string;
  deleteLabel: string;
  report: string;
  comment: string;
  all: string;
  addProject: string;
  postOpportunity: string;
  editProfile: string;
  emptyTitle: string;
  emptyBody: string;
  joinTeamReviewNotice: string;
  sendMessageHint: string;
  ownerAccessNotice: string;
  aboutTitle: string;
  aboutBody: string;
  roleOwner: string;
  roleAdmin: string;
  roleWorker: string;
  roleUser: string;
  spotlightTitle: string;
  spotlightSubtitle: string;
  changePhoto: string;
  changeBanner: string;
  removeImage: string;
  cvSummaryLabel: string;
  cvSummaryPlaceholder: string;
  shareCard: string;
  shareCardTitle: string;
  shareCardDownload: string;
  shareCardCopyLink: string;
  shareCardNative: string;
  ownerShowcaseTitle: string;
  ownerShowcaseSubtitle: string;
  teamRosterTitle: string;
  roleManagementTitle: string;
  noOwnerYet: string;
  adminControlsTitle: string;
  viewProfile: string;
}

export const STRINGS: Record<LanguageCode, StringPack> = {
  en: {
    lang: 'en',
    brandName: 'VN DIGITAL',
    tagline: 'The Global Network for Creative Professionals.',
    slogan: 'CREATE. CONNECT. INSPIRE.',
    authSubtitle:
      'Connect with creative directors, marketers, designers, photographers, and brands worldwide.',
    signInWithGoogle: 'Continue with Google',
    firebaseConnected: 'Connected to VN Cloud Firestore',
    firebaseNotConnectedTitle: 'Firebase Is Not Connected',
    firebaseNotConnectedBody:
      'This web app cannot connect to Firebase Authentication or Cloud Firestore. Local fallback mode is disabled. Verify your Firebase configuration and authorized domain.',
    navFeed: 'Network Feed',
    navDirectory: 'Talent Discovery',
    navPortfolio: 'Creative Portfolio',
    navJobs: 'Jobs & Collab',
    navMessages: 'Messages',
    navNotifications: 'Notifications',
    navProfile: 'Profile',
    navRecruitment: 'Join VN Team',
    navVerification: 'Verification',
    navSettings: 'Settings',
    navOwnerCenter: 'Owner Center',
    signOut: 'Sign Out',
    searchHint: 'Search talent, roles, skills, countries...',
    createPost: 'New Post',
    publish: 'Publish',
    cancel: 'Cancel',
    save: 'Save',
    apply: 'Apply',
    withdraw: 'Withdraw',
    deleteLabel: 'Delete',
    report: 'Report',
    comment: 'Comments',
    all: 'All',
    addProject: 'Add Project',
    postOpportunity: 'Post Opportunity',
    editProfile: 'Edit Profile',
    emptyTitle: 'Nothing here yet',
    emptyBody: 'Real Firestore records will appear here once published.',
    joinTeamReviewNotice: 'Your application is being reviewed by the VN team.',
    sendMessageHint: 'Write a professional message...',
    ownerAccessNotice:
      'Owner actions require server-verified authorization for njma6797@gmail.com.',
    aboutTitle: 'About VN Digital',
    aboutBody:
      'The Global Network for Creative Professionals — uniting 5 creative pillars, 34 specializations, portfolios, talent discovery, 5-step team recruitment, and server-verified trust tiers connected to the same Cloud Firestore backend as the VN Digital Android app.',
    roleOwner: 'Owner',
    roleAdmin: 'Moderator',
    roleWorker: 'Worker',
    roleUser: 'User',
    spotlightTitle: 'Featured Profiles & CVs',
    spotlightSubtitle: 'Owner, moderators, creative team, and verified members live from Firestore',
    changePhoto: 'Photo',
    changeBanner: 'Banner',
    removeImage: 'Remove',
    cvSummaryLabel: 'CV / Experience Summary',
    cvSummaryPlaceholder: 'Highlight your years of experience, notable campaigns, clients, and awards...',
    shareCard: 'Share Card',
    shareCardTitle: 'Ad-Style Share Card',
    shareCardDownload: 'Download PNG',
    shareCardCopyLink: 'Copy Link',
    shareCardNative: 'Share Image & Link',
    ownerShowcaseTitle: 'Platform Leadership',
    ownerShowcaseSubtitle: 'Official VN Digital owner, moderators, and team roster',
    teamRosterTitle: 'Moderators & Team',
    roleManagementTitle: 'Member Roles & Badges',
    noOwnerYet: 'The official owner profile will appear here once signed in with the verified owner account.',
    adminControlsTitle: 'Verified Owner Controls',
    viewProfile: 'View Profile',
  },
  ar: {
    lang: 'ar',
    brandName: 'VN DIGITAL',
    tagline: 'الشبكة العالمية للمحترفين المبدعين.',
    slogan: 'CREATE. CONNECT. INSPIRE.',
    authSubtitle:
      'تواصل مع المخرجين الإبداعيين والمسوقين والمصممين والمصورين والعلامات التجارية حول العالم.',
    signInWithGoogle: 'المتابعة باستخدام Google',
    firebaseConnected: 'متصل بسحابة VN Cloud Firestore',
    firebaseNotConnectedTitle: 'Firebase غير متصل',
    firebaseNotConnectedBody:
      'هذا الموقع غير متصل بخدمة Firebase Authentication أو Cloud Firestore. الوضع المحلي معطّل بالكامل. تحقق من إعدادات Firebase والنطاق المصرح به.',
    navFeed: 'آخر المنشورات',
    navDirectory: 'اكتشاف المواهب',
    navPortfolio: 'معرض الأعمال',
    navJobs: 'الوظائف والتعاون',
    navMessages: 'الرسائل',
    navNotifications: 'الإشعارات',
    navProfile: 'الملف الشخصي',
    navRecruitment: 'انضم لفريق VN',
    navVerification: 'التوثيق',
    navSettings: 'الإعدادات',
    navOwnerCenter: 'مركز المالك',
    signOut: 'تسجيل الخروج',
    searchHint: 'ابحث بالاسم أو التخصص أو المهارة أو الدولة...',
    createPost: 'منشور جديد',
    publish: 'نشر',
    cancel: 'إلغاء',
    save: 'حفظ',
    apply: 'تقديم',
    withdraw: 'سحب الطلب',
    deleteLabel: 'حذف',
    report: 'إبلاغ',
    comment: 'التعليقات',
    all: 'الكل',
    addProject: 'إضافة مشروع',
    postOpportunity: 'نشر فرصة',
    editProfile: 'تعديل الملف',
    emptyTitle: 'لا يوجد محتوى حالياً',
    emptyBody: 'ستظهر البيانات الحقيقية من Firestore هنا بمجرد نشرها.',
    joinTeamReviewNotice: 'طلبك قيد المراجعة حالياً من قِبل فريق VN.',
    sendMessageHint: 'اكتب رسالة احترافية...',
    ownerAccessNotice:
      'صلاحيات المالك محمية بالتحقق الخادمي للحساب njma6797@gmail.com.',
    aboutTitle: 'حول منصة VN Digital',
    aboutBody:
      'الشبكة العالمية للمحترفين المبدعين — تجمع 5 مجالات رئيسية و34 تخصصاً دقيقاً، معارض الأعمال، اكتشاف المواهب، التوظيف الرسمي (5 خطوات)، وشارات توثيق متحركة محمية مرتبطة بنفس قاعدة Cloud Firestore الخاصة بتطبيق أندرويد.',
    roleOwner: 'المالك',
    roleAdmin: 'مشرف',
    roleWorker: 'عامل',
    roleUser: 'مستخدم',
    spotlightTitle: 'أبرز البروفايلات والسير الذاتية',
    spotlightSubtitle: 'المالك والمشرفون وفريق العمل والأعضاء مباشرة من Firestore',
    changePhoto: 'صورة شخصية',
    changeBanner: 'بانر الغلاف',
    removeImage: 'إزالة',
    cvSummaryLabel: 'السيرة الذاتية / ملخص الخبرة',
    cvSummaryPlaceholder: 'اكتب نبذة عن سنوات خبرتك، أبرز الحملات، العملاء، والجوائز...',
    shareCard: 'بطاقة مشاركة',
    shareCardTitle: 'بطاقة مشاركة إعلانية بالصورة والرابط',
    shareCardDownload: 'تحميل الصورة PNG',
    shareCardCopyLink: 'نسخ الرابط',
    shareCardNative: 'مشاركة الصورة والرابط',
    ownerShowcaseTitle: 'لوحة المالك وقيادة المنصة',
    ownerShowcaseSubtitle: 'الملف الرسمي للمالك، المشرفين، وفريق العمل',
    teamRosterTitle: 'المشرفون والعاملون',
    roleManagementTitle: 'إدارة رتب وشارات الأعضاء',
    noOwnerYet: 'سيظهر بروفايل المالك الرسمي هنا بمجرد تسجيل الدخول بحساب المالك الموثق.',
    adminControlsTitle: 'أدوات المالك المحمية',
    viewProfile: 'عرض البروفايل',
  },
};
