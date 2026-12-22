import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { onAuthStateChanged, type User } from 'firebase/auth';
import { OWNER_EMAIL } from '../config/directory';
import { getFirebase, signOutUser, type FirebaseHandle } from '../services/firebase';
import {
  ensureUserBootstrapped,
  subscribeAuditLogs,
  subscribeConversations,
  subscribeJobs,
  subscribeMyJobApplications,
  subscribeNotifications,
  subscribePosts,
  subscribeProfiles,
  subscribeProjects,
  subscribeReports,
  subscribeTeamApplications,
  subscribeVerificationRequests,
} from '../services/firestoreService';
import { STRINGS, type StringPack } from '../locales/strings';
import type {
  AppNotification,
  AuditLogEntry,
  Conversation,
  FeedPost,
  JobApplication,
  JobListing,
  LanguageCode,
  ModerationReport,
  PortfolioProject,
  PublicProfile,
  TeamApplication,
  VerificationRequest,
} from '../types/models';

interface AppContextValue {
  firebaseReady: boolean;
  firebaseError: string | null;
  missingKeys: string[];
  handle: FirebaseHandle | null;
  authChecked: boolean;
  user: User | null;
  isVerifiedOwner: boolean;
  language: LanguageCode;
  strings: StringPack;
  setLanguage: (lang: LanguageCode) => void;
  reducedMotion: boolean;
  setReducedMotion: (v: boolean) => void;
  savedPostIds: string[];
  toggleSavedPost: (id: string) => void;
  profiles: PublicProfile[];
  currentProfile: PublicProfile | null;
  posts: FeedPost[];
  projects: PortfolioProject[];
  jobs: JobListing[];
  myJobApplications: JobApplication[];
  teamApplications: TeamApplication[];
  verificationRequests: VerificationRequest[];
  conversations: Conversation[];
  notifications: AppNotification[];
  reports: ModerationReport[];
  auditLogs: AuditLogEntry[];
  dataError: string | null;
  toast: string | null;
  showToast: (msg: string) => void;
  signOut: () => Promise<void>;
  activeConversation: Conversation | null;
  setActiveConversation: (c: Conversation | null) => void;
  selectedPeer: PublicProfile | null;
  setSelectedPeer: (p: PublicProfile | null) => void;
}

const AppContext = createContext<AppContextValue | null>(null);

function readPref<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}

function writePref(key: string, value: unknown): void {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // Ignore storage quota errors for UI preferences only
  }
}

export const AppProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const fb = useMemo(() => getFirebase(), []);

  const [authChecked, setAuthChecked] = useState(!fb.ready);
  const [user, setUser] = useState<User | null>(null);
  const [language, setLanguageState] = useState<LanguageCode>(() => readPref<LanguageCode>('vn_lang', 'en'));
  const [reducedMotion, setReducedMotionState] = useState<boolean>(() =>
    readPref<boolean>('vn_reduced_motion', false),
  );
  const [savedPostIds, setSavedPostIds] = useState<string[]>(() =>
    readPref<string[]>('vn_saved_posts', []),
  );

  const [profiles, setProfiles] = useState<PublicProfile[]>([]);
  const [posts, setPosts] = useState<FeedPost[]>([]);
  const [projects, setProjects] = useState<PortfolioProject[]>([]);
  const [jobs, setJobs] = useState<JobListing[]>([]);
  const [myJobApplications, setMyJobApplications] = useState<JobApplication[]>([]);
  const [teamApplications, setTeamApplications] = useState<TeamApplication[]>([]);
  const [verificationRequests, setVerificationRequests] = useState<VerificationRequest[]>([]);
  const [conversations, setConversations] = useState<Conversation[]>([]);
  const [notifications, setNotifications] = useState<AppNotification[]>([]);
  const [reports, setReports] = useState<ModerationReport[]>([]);
  const [auditLogs, setAuditLogs] = useState<AuditLogEntry[]>([]);
  const [dataError, setDataError] = useState<string | null>(null);
  const [toast, setToast] = useState<string | null>(null);
  const [activeConversation, setActiveConversation] = useState<Conversation | null>(null);
  const [selectedPeer, setSelectedPeer] = useState<PublicProfile | null>(null);

  const setLanguage = useCallback((lang: LanguageCode) => {
    setLanguageState(lang);
    writePref('vn_lang', lang);
  }, []);

  const setReducedMotion = useCallback((v: boolean) => {
    setReducedMotionState(v);
    writePref('vn_reduced_motion', v);
  }, []);

  const toggleSavedPost = useCallback((id: string) => {
    setSavedPostIds((prev) => {
      const next = prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id];
      writePref('vn_saved_posts', next);
      return next;
    });
  }, []);

  const showToast = useCallback((msg: string) => {
    setToast(msg);
  }, []);

  useEffect(() => {
    if (!toast) return;
    const t = window.setTimeout(() => setToast(null), 3200);
    return () => window.clearTimeout(t);
  }, [toast]);

  useEffect(() => {
    document.documentElement.lang = language;
    document.documentElement.dir = language === 'ar' ? 'rtl' : 'ltr';
  }, [language]);

  useEffect(() => {
    if (!fb.ready || !fb.handle) return;
    const unsub = onAuthStateChanged(fb.handle.auth, (u) => {
      setUser(u);
      setAuthChecked(true);
    });
    return () => unsub();
  }, [fb]);

  const isVerifiedOwner = useMemo(() => {
    if (!user) return false;
    return Boolean(user.emailVerified && user.email?.toLowerCase() === OWNER_EMAIL.toLowerCase());
  }, [user]);

  useEffect(() => {
    if (!fb.ready || !fb.handle || !user) {
      setProfiles([]);
      setPosts([]);
      setProjects([]);
      setJobs([]);
      setMyJobApplications([]);
      setTeamApplications([]);
      setVerificationRequests([]);
      setConversations([]);
      setNotifications([]);
      setReports([]);
      setAuditLogs([]);
      setDataError(null);
      return;
    }

    const db = fb.handle.db;
    const onErr = (msg: string) => setDataError(msg);

    ensureUserBootstrapped(db, user, language).catch((err: unknown) => {
      onErr(err instanceof Error ? err.message : 'Failed to initialize member profile.');
    });

    const unsubs = [
      subscribeProfiles(db, setProfiles, onErr),
      subscribePosts(db, setPosts, onErr),
      subscribeProjects(db, setProjects, onErr),
      subscribeJobs(db, setJobs, onErr),
      subscribeMyJobApplications(db, user.uid, setMyJobApplications, onErr),
      subscribeTeamApplications(db, user.uid, isVerifiedOwner, setTeamApplications, onErr),
      subscribeVerificationRequests(db, user.uid, isVerifiedOwner, setVerificationRequests, onErr),
      subscribeConversations(db, user.uid, setConversations, onErr),
      subscribeNotifications(db, user.uid, setNotifications, onErr),
    ];

    if (isVerifiedOwner) {
      unsubs.push(subscribeReports(db, setReports, onErr));
      unsubs.push(subscribeAuditLogs(db, setAuditLogs, onErr));
    }

    return () => {
      unsubs.forEach((u) => u());
    };
  }, [fb, user, isVerifiedOwner, language]);

  const currentProfile = useMemo<PublicProfile | null>(() => {
    if (!user) return null;
    const found = profiles.find((p) => p.userId === user.uid);
    if (found) return found;
    return {
      id: user.uid,
      userId: user.uid,
      fullName: user.displayName ?? 'Creative Member',
      username: `member_${user.uid.slice(0, 5)}`,
      headline: '',
      bio: '',
      category: 'Creative Advertising',
      specialization: 'Creative Director',
      skills: [],
      country: 'United Kingdom',
      availability: 'available',
      verificationLevel: isVerifiedOwner ? 'vn_owner' : 'none',
      portfolioCount: 0,
      followersCount: 0,
    };
  }, [profiles, user, isVerifiedOwner]);

  const handleSignOut = useCallback(async () => {
    if (!fb.handle) return;
    await signOutUser(fb.handle);
    setActiveConversation(null);
    setSelectedPeer(null);
  }, [fb]);

  const value: AppContextValue = {
    firebaseReady: fb.ready,
    firebaseError: fb.error,
    missingKeys: fb.missingKeys,
    handle: fb.handle,
    authChecked,
    user,
    isVerifiedOwner,
    language,
    strings: STRINGS[language],
    setLanguage,
    reducedMotion,
    setReducedMotion,
    savedPostIds,
    toggleSavedPost,
    profiles,
    currentProfile,
    posts,
    projects,
    jobs,
    myJobApplications,
    teamApplications,
    verificationRequests,
    conversations,
    notifications,
    reports,
    auditLogs,
    dataError,
    toast,
    showToast,
    signOut: handleSignOut,
    activeConversation,
    setActiveConversation,
    selectedPeer,
    setSelectedPeer,
  };

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
};

// eslint-disable-next-line react-refresh/only-export-components
export function useApp(): AppContextValue {
  const ctx = useContext(AppContext);
  if (!ctx) throw new Error('useApp must be used inside AppProvider');
  return ctx;
}
