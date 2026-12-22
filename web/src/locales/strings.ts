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
      'The Global Network for Creative Professionals — uniting 5 creative pillars, 34 specializations, portfolios, talent discovery, 5-step team recruitment, and 4 server-verified trust tiers connected to the same Cloud Firestore backend as the VN Digital Android app.',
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
      'الشبكة العالمية للمحترفين المبدعين — تجمع 5 مجالات رئيسية و34 تخصصاً دقيقاً، معارض الأعمال، اكتشاف المواهب، التوظيف الرسمي (5 خطوات)، و4 مستويات توثيق محمية مرتبطة بنفس قاعدة Cloud Firestore الخاصة بتطبيق أندرويد.',
  },
};
